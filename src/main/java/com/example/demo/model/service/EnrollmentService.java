package com.example.demo.model.service;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.model.domain.Enrollment;
import com.example.demo.model.domain.Member;
import com.example.demo.model.domain.Post;
import com.example.demo.model.dto.Notification;
import com.example.demo.model.dto.SeatMessage;
import com.example.demo.model.repository.EnrollmentRepository;
import com.example.demo.model.repository.MemberRepository;
import com.example.demo.model.repository.PostRepository;

@Service
public class EnrollmentService {
    private final EnrollmentRepository enrollmentRepository;
    private final PostRepository postRepository;
    private final MemberRepository memberRepository;
    private final ApplicationEventPublisher eventPublisher;

    public EnrollmentService(EnrollmentRepository enrollmentRepository, PostRepository postRepository,
            MemberRepository memberRepository, ApplicationEventPublisher eventPublisher) {
        this.enrollmentRepository = enrollmentRepository;
        this.postRepository = postRepository;
        this.memberRepository = memberRepository;
        this.eventPublisher = eventPublisher;
    }

    public List<Enrollment> findMine(String username) {
        return enrollmentRepository.findByMember_UsernameOrderByIdDesc(username);
    }

    /** 바구니 전체를 한 트랜잭션으로 확정한다. 중간에 실패하면 앞선 신청도 롤백한다. */
    @Transactional
    public int confirm(String username, Collection<Long> postIds) {
        if (postIds == null || postIds.isEmpty()) {
            throw new IllegalStateException("바구니가 비어 있습니다.");
        }
        if (postIds.stream().anyMatch(id -> id == null || id < 1)) {
            throw new IllegalArgumentException("모집글 번호가 올바르지 않습니다.");
        }
        Member member = memberRepository.findByUsername(username)
            .orElseThrow(() -> new IllegalStateException("회원이 존재하지 않습니다."));
        // 모든 요청이 번호순으로 잠가 F,G와 G,F가 서로 기다리는 교착 상태를 막는다.
        Set<Long> ids = new TreeSet<>(postIds);
        for (Long postId : ids) {
            Post post = postRepository.findByIdForUpdate(postId)
                .orElseThrow(() -> new IllegalStateException("삭제된 모집글이 바구니에 있습니다."));
            if (!post.isRecruit()) {
                throw new IllegalStateException("일반 글은 신청할 수 없습니다 : " + post.getTitle());
            }
            if (enrollmentRepository.existsByMemberAndPost(member, post)) {
                throw new IllegalStateException("이미 신청한 모집글입니다 : " + post.getTitle());
            }
            if (post.isFull()) {
                throw new IllegalStateException("정원이 마감되었습니다 : " + post.getTitle());
            }
            Enrollment enrollment = new Enrollment();
            enrollment.setMember(member);
            enrollment.setPost(post);
            enrollment.setCreatedAt(LocalDateTime.now());
            try {
                // 스냅숏 조회에서 놓친 동시 중복 신청도 DB UNIQUE 제약으로 막는다.
                enrollmentRepository.saveAndFlush(enrollment);
            } catch (DataIntegrityViolationException e) {
                throw new IllegalStateException("이미 신청한 모집글입니다 : " + post.getTitle(), e);
            }
            post.setAppliedCount(post.getAppliedCount() + 1);
            postRepository.save(post);
            // DB 커밋이 성공한 뒤에만 RealtimeNotifier가 브라우저로 전송한다.
            eventPublisher.publishEvent(SeatMessage.from(post));
            String writer = post.getAuthor().getUsername();
            if (!writer.equals(username)) {
                eventPublisher.publishEvent(new Notification(writer,
                    member.getName() + "님이 '" + post.getTitle() + "' 에 신청했습니다. ("
                        + post.getAppliedCount() + "/" + post.getCapacity() + ")", post.getId()));
            }
        }
        return ids.size();
    }

    /** 본인 신청만 취소하고, 변경 감지로 모집글의 신청 인원을 줄인다. */
    @Transactional
    public void cancel(Long id, String username) {
        Enrollment enrollment = enrollmentRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "신청 내역이 존재하지 않습니다."));
        if (!enrollment.getMember().getUsername().equals(username)) {
            throw new AccessDeniedException("본인의 신청만 취소할 수 있습니다.");
        }
        // 취소도 신청과 같은 모집글 잠금을 사용해야 인원 변경이 서로 덮어쓰이지 않는다.
        Post post = postRepository.findByIdForUpdate(enrollment.getPost().getId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "모집글이 존재하지 않습니다."));
        // 같은 취소가 동시에 들어와도 먼저 취소된 신청을 다시 차감하지 않는다.
        enrollment = enrollmentRepository.findByIdForUpdate(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "신청 내역이 존재하지 않습니다."));
        if (post.getAppliedCount() < 1) {
            throw new IllegalStateException("신청 인원 정보가 올바르지 않습니다.");
        }
        enrollmentRepository.delete(enrollment);
        // 같은 트랜잭션에서 관리 중인 Post이므로 save() 없이 UPDATE된다.
        post.setAppliedCount(post.getAppliedCount() - 1);
        eventPublisher.publishEvent(SeatMessage.from(post));
        String writer = post.getAuthor().getUsername();
        if (!writer.equals(username)) {
            eventPublisher.publishEvent(new Notification(writer,
                enrollment.getMember().getName() + "님이 '" + post.getTitle() + "' 신청을 취소했습니다.",
                post.getId()));
        }
    }
}
