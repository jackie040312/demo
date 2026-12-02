package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.model.domain.Enrollment;
import com.example.demo.model.domain.Member;
import com.example.demo.model.domain.Post;
import com.example.demo.model.repository.EnrollmentRepository;
import com.example.demo.model.repository.MemberRepository;
import com.example.demo.model.repository.PostRepository;
import com.example.demo.model.service.EnrollmentService;

/** 실제 HTTP 요청·MySQL 트랜잭션을 동시에 실행하고, 이 테스트의 데이터만 정리한다. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = "spring.jpa.show-sql=false")
class Week13ConcurrencyTests {
    private static final String PASSWORD = "test-password-13";
    @LocalServerPort int port;
    @Autowired MemberRepository members;
    @Autowired PostRepository posts;
    @Autowired EnrollmentRepository enrollments;
    @Autowired EnrollmentService service;
    @Autowired PlatformTransactionManager transactionManager;
    @Autowired PasswordEncoder encoder;
    @Autowired JdbcTemplate jdbc;
    private final HttpClient client = HttpClient.newBuilder()
        .version(HttpClient.Version.HTTP_1_1).connectTimeout(Duration.ofSeconds(5)).build();
    private final List<Member> applicants = new ArrayList<>();
    private final List<Post> fixtures = new ArrayList<>();
    private Member writer;
    private Post d;
    private Post e;
    private Post f;
    private Post g;
    private Post regular;

    @BeforeEach
    void fixture() {
        String prefix = "w13" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        String encoded = encoder.encode(PASSWORD);
        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            writer = member(prefix + "writer", encoded);
            for (int i = 0; i < 30; i++) applicants.add(member(prefix + i, encoded));
            d = post("D", 1);
            e = post("E", 5);
            f = post("F", 30);
            g = post("G", 30);
            regular = post("일반 글", null);
        });
    }

    private Member member(String username, String encoded) {
        Member member = new Member();
        member.setUsername(username);
        member.setName("13주차 검증용");
        member.setPassword(encoded);
        member.setRole("USER");
        return members.saveAndFlush(member);
    }

    private Post post(String title, Integer capacity) {
        Post post = new Post();
        post.setTitle("동시성 검증 " + title);
        post.setContent("테스트 종료 후 정리되는 모집글");
        post.setAuthor(writer);
        post.setCapacity(capacity);
        post.setCreatedAt(LocalDateTime.now());
        fixtures.add(posts.saveAndFlush(post));
        return post;
    }

    @AfterEach
    void cleanup() {
        if (writer == null) return;
        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            for (Member member : applicants) {
                enrollments.deleteAll(enrollments.findByMember_UsernameOrderByIdDesc(member.getUsername()));
            }
            enrollments.flush();
            posts.deleteAllById(fixtures.stream().map(Post::getId).toList());
            posts.flush();
            members.deleteAllById(applicants.stream().map(Member::getId).toList());
            members.deleteById(writer.getId());
        });
    }

    @Test
    void thirtyApplicantsForOneSeatGetOneSuccessAndTwentyNineConflicts() throws Exception {
        List<Result> results = race(30, i -> enroll(applicants.get(i), d.getId().toString()));
        assertResults("D 정원 1", results, 1, 29);
        assertCounts(d, 1);
    }

    @Test
    void thirtyApplicantsForFiveSeatsGetFiveSuccessesWithoutServerErrors() throws Exception {
        List<Result> results = race(30, i -> enroll(applicants.get(i), e.getId().toString()));
        assertResults("E 정원 5", results, 5, 25);
        assertCounts(e, 5);
    }

    @Test
    void sameMemberApplyingFiveTimesGetsOneSuccessAndFriendlyDuplicateErrors() throws Exception {
        List<Result> results = race(5, i -> enroll(applicants.getFirst(), e.getId().toString()));
        assertResults("같은 회원 5회", results, 1, 4);
        assertThat(results.stream().filter(result -> result.status() == 409))
            .allSatisfy(result -> assertThat(result.body()).contains("이미 신청한 모집글입니다"));
        assertCounts(e, 1);
    }

    @Test
    void thirtyReversedBasketsAllSucceedWithoutDeadlocks() throws Exception {
        List<Result> results = race(30, i -> enroll(applicants.get(i), i % 2 == 0
            ? f.getId() + "," + g.getId() : g.getId() + "," + f.getId()));
        assertResults("F,G 순서 섞기", results, 30, 0);
        assertCounts(f, 30);
        assertCounts(g, 30);
    }

    @Test
    void apiRequiresAuthenticationValidatesRecruitmentAndDeduplicatesIds() throws Exception {
        assertThat(request(null, PASSWORD, "/api/enrollments?postIds=" + e.getId()).status()).isEqualTo(401);
        assertThat(request(applicants.getFirst(), "wrong", "/api/enrollments?postIds=" + e.getId()).status()).isEqualTo(401);
        Result nonRecruitment = enroll(applicants.getFirst(), regular.getId().toString());
        assertThat(nonRecruitment.status()).isEqualTo(409);
        assertThat(nonRecruitment.body()).contains("일반 글은 신청할 수 없습니다");
        assertThat(enroll(applicants.getFirst(), "abc").status()).isEqualTo(400);
        assertThat(enroll(applicants.getFirst(), "0").status()).isEqualTo(400);
        assertThat(request(applicants.getFirst(), PASSWORD, "/api/enrollments").status()).isEqualTo(400);
        Result success = enroll(applicants.getFirst(), e.getId() + "," + e.getId());
        assertThat(success.status()).isEqualTo(200);
        assertThat(success.body()).contains(applicants.getFirst().getUsername(), "1개 모집글 신청이 확정되었습니다.");
        assertCounts(e, 1);
        HttpRequest page = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/rush.html"))
            .header("Authorization", authorization(applicants.getFirst(), PASSWORD)).GET().build();
        HttpResponse<String> response = client.send(page, HttpResponse.BodyHandlers.ofString());
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("동시 신청 실험", "/js/rush.js", "id=\"reverse\"");
    }

    @Test
    void rejectedLastPostRollsBackWholeApiRequest() throws Exception {
        assertThat(enroll(applicants.getFirst(), e.getId().toString()).status()).isEqualTo(200);
        Result result = enroll(applicants.getFirst(), d.getId() + "," + e.getId());
        assertThat(result.status()).isEqualTo(409);
        assertThat(result.body()).contains("이미 신청한 모집글입니다");
        assertCounts(d, 0);
        assertCounts(e, 1);
        for (int i = 1; i < 5; i++) service.confirm(applicants.get(i).getUsername(), List.of(e.getId()));
        Result full = enroll(applicants.get(5), d.getId() + "," + e.getId());
        assertThat(full.status()).isEqualTo(409);
        assertThat(full.body()).contains("정원이 마감되었습니다");
        assertCounts(d, 0);
        assertCounts(e, 5);
    }

    @Test
    void databaseUniqueConstraintRejectsDuplicateEnrollmentDirectly() throws Exception {
        Member member = applicants.getFirst();
        service.confirm(member.getUsername(), List.of(e.getId()));
        assertThatThrownBy(() -> new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            Enrollment duplicate = new Enrollment();
            duplicate.setMember(member);
            duplicate.setPost(e);
            duplicate.setCreatedAt(LocalDateTime.now());
            enrollments.saveAndFlush(duplicate);
        })).isInstanceOf(DataIntegrityViolationException.class);
        assertCounts(e, 1);
    }

    @Test
    void simultaneousCancellationOfSameEnrollmentDecrementsOnlyOnce() throws Exception {
        Member first = applicants.getFirst();
        service.confirm(first.getUsername(), List.of(e.getId()));
        service.confirm(applicants.get(1).getUsername(), List.of(e.getId()));
        Long enrollmentId = enrollments.findByMember_UsernameOrderByIdDesc(first.getUsername()).getFirst().getId();
        List<Result> results = race(5, i -> {
            try {
                service.cancel(enrollmentId, first.getUsername());
                return new Result(200, "취소");
            } catch (ResponseStatusException ex) {
                return new Result(ex.getStatusCode().value(), ex.getReason());
            }
        });
        assertThat(results.stream().filter(result -> result.status() == 200)).hasSize(1);
        assertThat(results.stream().filter(result -> result.status() == 404)).hasSize(4);
        assertCounts(e, 1);
    }

    @Test
    void concurrentNewApplicationsAndCancellationsKeepCountConsistent() throws Exception {
        for (int i = 0; i < 10; i++) service.confirm(applicants.get(i).getUsername(), List.of(f.getId()));
        List<Long> ids = applicants.subList(0, 10).stream().map(member ->
            enrollments.findByMember_UsernameOrderByIdDesc(member.getUsername()).getFirst().getId()).toList();
        List<Result> results = race(20, i -> {
            if (i < 10) service.cancel(ids.get(i), applicants.get(i).getUsername());
            else service.confirm(applicants.get(i).getUsername(), List.of(f.getId()));
            return new Result(200, "완료");
        });
        assertResults("신청·취소 혼합", results, 20, 0);
        assertCounts(f, 10);
    }

    private Result enroll(Member member, String ids) throws Exception {
        return request(member, PASSWORD, "/api/enrollments?postIds=" + ids);
    }

    private String authorization(Member member, String password) {
        return "Basic " + Base64.getEncoder().encodeToString(
            (member.getUsername() + ":" + password).getBytes(StandardCharsets.UTF_8));
    }

    private Result request(Member member, String password, String path) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
            .timeout(Duration.ofSeconds(20)).header("Accept", "application/json")
            .POST(HttpRequest.BodyPublishers.noBody());
        if (member != null) builder.header("Authorization", authorization(member, password));
        HttpResponse<String> response = client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        return new Result(response.statusCode(), response.body());
    }

    private List<Result> race(int count, ConcurrentRequest action) throws Exception {
        CountDownLatch ready = new CountDownLatch(count);
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(count);
        try {
            List<Future<Result>> jobs = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                final int index = i;
                jobs.add(executor.submit(() -> {
                    ready.countDown();
                    if (!start.await(10, TimeUnit.SECONDS)) throw new AssertionError("동시 출발 실패");
                    return action.run(index);
                }));
            }
            assertThat(ready.await(10, TimeUnit.SECONDS)).isTrue();
            start.countDown();
            List<Result> results = new ArrayList<>();
            for (Future<Result> job : jobs) results.add(job.get(25, TimeUnit.SECONDS));
            return results;
        } finally {
            start.countDown();
            executor.shutdownNow();
            assertThat(executor.awaitTermination(5, TimeUnit.SECONDS)).isTrue();
        }
    }

    private void assertResults(String label, List<Result> results, long success, long conflicts) {
        assertThat(results.stream().filter(result -> result.status() == 200)).hasSize((int) success);
        assertThat(results.stream().filter(result -> result.status() == 409)).hasSize((int) conflicts);
        assertThat(results).allSatisfy(result -> assertThat(result.status()).isIn(200, 409));
        System.out.printf("WEEK13 %s: success=%d, conflict=%d, errors=0%n", label, success, conflicts);
    }

    private void assertCounts(Post post, int expected) {
        assertThat(posts.findById(post.getId()).orElseThrow().getAppliedCount()).isEqualTo(expected);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM enrollments WHERE post_id=?", Long.class, post.getId()))
            .isEqualTo((long) expected);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) - COUNT(DISTINCT member_id) FROM enrollments WHERE post_id=?",
            Long.class, post.getId())).isZero();
    }

    private record Result(int status, String body) { }

    @FunctionalInterface
    private interface ConcurrentRequest { Result run(int index) throws Exception; }
}
