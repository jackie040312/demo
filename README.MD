# 자바웹프로그래밍 2주차

> 2026년 9월 10일
>
> 20231145 신동우

## 이번 주에 배운 내용

이번 수업에서는 VS Code로 Spring Boot 개발 환경을 설정하고, Controller와 Thymeleaf를 사용해 웹페이지를 연결해 봤다.

- Java 25, Spring Boot 4.1.1, Maven 프로젝트 생성
- Java와 Spring Boot용 VS Code 확장 프로그램 설치
- Spring Boot 내장 Tomcat을 8080 포트로 실행
- MVC 구조와 DispatcherServlet의 역할 확인
- Controller의 데이터를 Thymeleaf 화면에 출력
- GitHub에 실습 코드 업로드

## 프로젝트 구조와 실행

주요 파일은 다음과 같다.

```text
src/main
├── java/com/example/demo
│   ├── DemoApplication.java
│   └── DemoController.java
└── resources/templates
    ├── index.html
    ├── hello.html
    └── hello2.html
```

[DemoApplication.java](src/main/java/com/example/demo/DemoApplication.java)가 프로그램의 시작점이다. VS Code에서 파일을 열고 `Ctrl + F5`를 누르면 실행할 수 있다.

```powershell
.\mvnw.cmd spring-boot:run
```

- 메인 페이지: `http://localhost:8080/`
- 첫 번째 페이지: `http://localhost:8080/hello`
- 두 번째 페이지: `http://localhost:8080/hello2`

## MVC와 Thymeleaf

브라우저에서 URL을 요청하면 `DispatcherServlet`이 알맞은 Controller를 찾는다. Controller는 Model에 데이터를 담고 화면 이름을 반환하며, Thymeleaf가 그 데이터를 HTML에 넣어 보여 준다.

```java
@GetMapping("/hello")
public String hello(Model model) {
    model.addAttribute("data", "반갑습니다.");
    return "hello";
}
```

```html
<p th:text="${data}"></p>
```

처음에는 `/hello.html`로 직접 연결했지만 404 오류가 났다. `templates` 안의 HTML은 Controller를 통해 연결해야 하고, Model의 속성 이름과 `${...}`의 변수 이름도 같아야 한다는 것을 알게 됐다.

## 2주차 과제

- [hello.html](src/main/resources/templates/hello.html)에 `/hello2` 링크 추가
- [DemoController.java](src/main/java/com/example/demo/controller/DemoController.java)에 `hello2()` 매핑 추가
- 이름, 인사말, 오늘, 날씨, 상태 총 5개 속성을 Model에 저장
- [hello2.html](src/main/resources/templates/hello2.html)에서 5개 값 출력

### 최종 실행 화면

![두 번째 Hello 페이지 실행 결과](docs/images/hello2-result.png)

## 느낀 점

직접 URL 매핑을 해 보면서 URL, Controller의 반환값, HTML 파일 이름이 서로 연결된다는 점을 이해했다. Model과 Thymeleaf로 데이터를 전달하는 과정도 실습해 보니 MVC 구조가 전보다 조금 더 익숙해졌다.

---

# 자바웹프로그래밍 3주차

> 2026년 9월 16일  
> 20231145 신동우

## 이번 주 실습 내용

이번 수업에서는 Bootstrap 포트폴리오 템플릿을 Spring Boot 프로젝트에 적용하고, 내 소개와 관심 기술을 담은 개인 포트폴리오로 수정했다.

- HTML 템플릿을 `templates` 폴더에 적용
- CSS, JavaScript, 이미지, 폰트를 `static` 폴더에 분리
- Thymeleaf를 이용해 정적 파일과 페이지 경로 연결
- 메뉴와 자기소개를 한글로 수정하고 프로필 이미지 적용
- 웹, AI, 보안, 게임의 4개 기술 영역과 아이콘 구성
- 기술별 상세 페이지를 `public` 폴더에 추가
- PC와 모바일 화면에서 반응형 레이아웃 확인

## 주요 프로젝트 구조

```text
src/main/resources
├── templates
│   └── index.html
├── public
│   ├── detailed_web.html
│   ├── detailed_ai.html
│   ├── detailed_security.html
│   └── detailed_game.html
└── static
    ├── css
    ├── fonts
    ├── images
    └── js
```

`templates`의 메인 화면은 Thymeleaf가 처리하고, `static`은 CSS나 이미지 같은 정적 파일을 보관한다. 별도의 Controller가 필요 없는 기술 상세 페이지는 `public`에 작성했다.

## 포트폴리오 구현

메인 페이지에는 이름, 전공, 관심 분야와 학습 목표를 작성했다. 기술 영역은 웹, 인공지능, 보안, 게임으로 나누고 각 영역에 맞는 Bootstrap 아이콘을 사용했다.

각 카드의 `자세히 보기` 버튼을 누르면 기술별 상세 페이지가 새 창으로 열린다. 새 창에서 기존 페이지를 조작하지 못하도록 다음 속성도 함께 사용했다.

- 메인 페이지: `http://localhost:8080/`
- 웹 상세 페이지: `http://localhost:8080/detailed_web.html`
- AI 상세 페이지: `http://localhost:8080/detailed_ai.html`
- 보안 상세 페이지: `http://localhost:8080/detailed_security.html`
- 게임 상세 페이지: `http://localhost:8080/detailed_game.html`

## 느낀 점

완성된 템플릿을 Spring Boot 구조에 맞게 옮기면서 `templates`, `static`, `public` 폴더의 차이를 이해할 수 있었다. 같은 디자인을 재활용해 여러 상세 페이지를 만들고 모바일 화면까지 확인하면서, 웹페이지를 구조적으로 관리하는 방법을 배웠다.

---

# 자바웹프로그래밍 4주차

> 2026년 9월 23일
>
> 20231145 신동우

## 이번 주 실습 내용

이번 수업에서는 Spring Boot와 MySQL을 연결하고, DB에 저장한 사용자 목록을 웹페이지에 출력했다. (강의자료 29페이지까지)

- JPA와 MySQL Connector를 설정하고 `spring` 데이터베이스 연결
- Controller, Service, Repository, Entity로 역할 분리
- `TestDB` 엔티티로 `testdb` 테이블 자동 생성
- `findAll()`로 전체 사용자를 조회하고 `th:each`로 표에 출력

## 데이터가 화면에 나오는 과정

`/testdb` 요청 → Controller → Service → Repository → MySQL 조회 → Model에 저장 → `testdb.html` 출력

Controller에서 목록을 `users`로 전달하고, 화면에서는 다음 코드로 아이디와 이름을 출력했다.

```html
<tr th:each="user : ${users}">
    <td th:text="${user.id}"></td>
    <td th:text="${user.name}"></td>
</tr>
```

## 실행 결과

실행 전 MySQL에 `spring` DB를 만들고, 프로젝트 최상위의 `application-local.properties`에 `spring.datasource.password=본인_DB_비밀번호`를 설정한다. 이 파일은 GitHub 업로드에서 제외된다. 파일 없이 실행할 때는 `DB_PASSWORD` 환경변수를 설정해도 된다.

[실습 SQL](docs/sql/week4-testdb.sql)로 **홍길동**, **아저씨**를 추가한 뒤 [사용자 목록 페이지](http://localhost:8080/testdb)에서 정상 출력을 확인했다. 기존 메인 화면과 Hello 페이지도 정상 작동했다.

![4주차 MySQL 사용자 목록 실행 결과](docs/images/week4-testdb-result.png)

## 느낀 점

역할별로 파일을 나누면서 요청과 데이터 조회의 흐름을 이해했다. DB에 저장한 값이 화면에 나오는 것을 보니 JPA와 Thymeleaf의 연결 과정이 더 잘 와닿았다.

## 4주차 과제 (32페이지)

`TestDB`에 나이(`age`)와 성별(`gender`)을 추가하고, [과제 SQL](docs/sql/week4-task32.sql)로 사용자 정보를 입력했다. 기존 두 명의 빈 정보를 채우고 김영희·이철수를 추가해, `/testdb`에서 네 명의 아이디·이름·나이·성별을 확인했다.

![4주차 과제 사용자 정보 출력 결과](docs/images/week4-task32-result.png)

---

# 자바웹프로그래밍 5주차

> 2026년 9월 30일
>
> 20231145 신동우

## 이번 주 실습 내용

이번 수업에서는 추가자료의 로그인·회원가입 화면을 활용해 회원가입, 로그인, 로그아웃을 구현했다. 기존 포트폴리오는 유지하고 회원 메뉴를 연결했다. (강의자료 29페이지까지)

- Spring Security로 로그인 여부에 따라 페이지 접근 제한
- `Member` 엔티티와 Repository로 회원 정보를 MySQL에 저장
- BCrypt로 비밀번호를 해시 처리하고, 중복 아이디와 비밀번호 확인 검사
- 로그인하면 아이디와 로그아웃 버튼을 표시하고, 로그아웃하면 세션 종료
- `/testdb`는 로그인한 사용자만 접근하도록 설정

## 실행과 확인

[회원가입](http://localhost:8080/signup) → [로그인](http://localhost:8080/login) → [사용자 목록](http://localhost:8080/testdb) → 로그아웃 순서로 확인할 수 있다.

### 로그인 화면

![5주차 로그인 화면](docs/images/week5-login.jpg)

### 회원가입 화면

![5주차 회원가입 화면](docs/images/week5-signup.jpg)

## DB 계정 정보와 GitHub 업로드

DB 계정 정보는 `src/main/resources/application-secret.properties`에 따로 보관하고, `.gitignore`에 등록해 업로드에서 제외했다. `application.properties`는 이 파일을 불러오도록 설정했다.

다른 PC에서 실행하려면 위 파일을 만들고 본인의 `spring.datasource.username`과 `spring.datasource.password`를 입력하면 된다. 대신 `DB_USERNAME`, `DB_PASSWORD` 환경변수로 설정해도 된다. 4주차 방식인 프로젝트 최상위 `application-local.properties`도 계속 사용할 수 있다.

로그인 유지 기능의 비밀키인 `app.security.remember-me-key`도 비공개 설정 파일에 추가했다. 다른 PC에서는 충분히 긴 무작위 키를 이 항목이나 `REMEMBER_ME_KEY` 환경변수에 설정해야 한다. 키는 서버를 다시 실행해도 같은 값을 사용하고, GitHub에는 올리지 않는다.

## 5주차 과제 (29페이지)

- ‘로그인 상태 유지’를 체크하면 7일 동안 유효한 `remember-me` 쿠키를 발급하도록 설정했다.
- 기존 세션 없이 쿠키만으로 다시 접속해도 로그인되고, 로그아웃하면 쿠키가 삭제되는 것을 테스트했다.
- 비밀번호와 비밀번호 확인이 다르면 ‘비밀번호가 일치하지 않습니다.’를 표시하고 DB에 저장하지 않도록 했다.
- 자동 테스트 7개로 기존 로그인 기능과 과제 내용을 함께 확인했다.

## 느낀 점

비밀번호는 원문으로 저장하지 않고 해시로 비교한다는 점을 배웠다. 로그인 기능뿐 아니라 DB 비밀번호가 GitHub에 올라가지 않도록 설정 파일을 분리하는 것도 중요하다는 것을 알게 됐다.

---

# 자바웹프로그래밍 6주차

> 2026년 10월 7일
>
> 20231145 신동우

## 이번 주 실습 내용

이번 수업에서는 로그인한 회원의 권한에 따라 접근할 수 있는 화면을 구분하고 관리자용 회원 관리 페이지를 만들었다.

- `USER`, `MANAGER`, `ADMIN` 세 가지 권한 구성
- `/mypage`에서 로그인한 본인의 회원 정보 확인
- `/testdb`는 `MANAGER`와 `ADMIN`만 접근 가능
- `/admin/**`는 `ADMIN`만 접근 가능
- 관리자 페이지에서 회원 권한 변경 및 회원 삭제
- 관리자가 자신의 권한을 변경하거나 자기 계정을 삭제하지 못하도록 보호
- URL 보안과 `@PreAuthorize` 메서드 보안을 함께 적용

## 권한별 접근 결과

| 페이지 | USER | MANAGER | ADMIN |
|---|:---:|:---:|:---:|
| 내 정보 (`/mypage`) | O | O | O |
| 회원 목록 (`/testdb`) | 403 | O | O |
| 관리자 (`/admin/**`) | 403 | 403 | O |

권한을 변경한 회원은 기존 로그인 세션에 이전 권한이 남아 있기 때문에 로그아웃 후 다시 로그인해야 새 권한이 적용된다.

## 느낀 점

메뉴를 숨기는 것만으로는 보안이 되지 않으며, 서버에서 URL과 서비스 메서드의 권한을 모두 검사해야 한다는 것을 알게 됐다. 관리자 계정 자체를 보호하는 예외 처리도 실제 서비스에서 중요한 부분이라는 점을 배웠다.

---

# 자바웹프로그래밍 7주차

> 2026년 10월 21일
>
> 20231145 신동우

## 이번 주 실습 내용

이번 수업에서는 기존 회원 관리 기능을 JSON 기반 REST API로 만들고, JavaScript의 `fetch`로 화면을 새로고침하지 않고 데이터를 처리했다. 엔티티 대신 응답 DTO를 사용해 비밀번호가 JSON에 포함되지 않도록 했다.

- `/api/hello`, `/api/me`로 REST API와 JSON 응답 확인
- 관리자 회원 조회·등록·권한 변경·삭제 API 구현
- 세션과 Basic 인증을 같은 API에 적용하고, 일반 회원의 관리자 API 접근은 403으로 제한
- 등록은 201, 권한 변경은 200, 삭제는 204, 잘못된 요청은 400으로 응답
- 아이디·이름 검색과 공통 API 오류 처리 구현

## 주요 API

| 메서드 | 주소 | 기능 |
|---|---|---|
| GET | `/api/admin/members?keyword=student` | 회원 목록 및 검색 |
| POST | `/api/admin/members` | 회원 등록 |
| PATCH | `/api/admin/members/{id}/role` | 권한 변경 |
| DELETE | `/api/admin/members/{id}` | 회원 삭제 |

관리자 화면의 검색, 등록, 변경, 삭제 버튼은 같은 API를 호출하며 결과 데이터만 다시 그린다. 중복 아이디나 필수값 누락 같은 오류는 `@RestControllerAdvice`에서 `{"error":"메시지"}` 형식으로 한 번에 처리했다.

## 느낀 점

HTTP 메서드와 상태 코드를 구분해 사용하면서 REST API의 흐름을 이해했다. 요청·응답 DTO를 분리하면 입력값을 제한하고 비밀번호 같은 정보가 노출되는 문제도 막을 수 있다는 것을 배웠다.

---

# 자바웹프로그래밍 9주차

> 2026년 11월 4일
>
> 20231145 신동우

## 이번 주 실습 내용

이번 수업에서는 제공된 화면을 활용해 게시판 CRUD와 작성자 본인 확인 기능을 만들었다. 게시글과 회원을 연결하고, 로그인한 계정이 작성자로 자동 저장되도록 했다.

- `Post` 엔티티와 `@ManyToOne`으로 게시글·회원 관계 설정
- Controller → Service → Repository 구조로 목록·상세·작성·수정·삭제 구현
- 목록과 상세는 누구나 볼 수 있고, 글쓰기는 로그인 후 이용
- 수정은 작성자만, 삭제는 작성자와 관리자만 가능하도록 서버에서 검사
- 제목·내용 누락 검사, CSRF 보호, 없는 글의 404 화면 적용

## 27페이지 과제

- 상세 화면에서 `read(id)`를 호출할 때마다 조회수를 1씩 올리고 DB에 저장했다. 목록과 상세에 같은 조회수를 표시한다.
- `/board/my`에서 로그인한 본인의 글만 최신순으로 조회한다. 기존 목록 화면을 재사용하고 제목은 ‘내가 쓴 글’로 바꿨다.
- 로그인하지 않고 `/board/my`에 접속하면 로그인 화면으로 이동한다.

서버 실행 후 [게시판](http://localhost:8080/board)에서 확인할 수 있다. 로그인하면 ‘글쓰기’와 ‘내가 쓴 글’ 버튼이 나타난다. 작성한 글은 MySQL에 저장되므로 GitHub에는 코드만 올라간다.

## 느낀 점

버튼을 숨기는 것뿐 아니라 서버에서도 작성자를 확인해야 다른 사람의 글을 보호할 수 있다는 것을 배웠다. 리포지토리 메서드 이름으로 조회 조건과 정렬을 지정하고, 같은 화면을 전체 글과 내 글 목록에 재사용하는 방식도 익혔다.

---

# 자바웹프로그래밍 10주차

> 2026년 11월 11일
>
> 20231145 신동우

## 이번 주 실습 내용

이번 수업에서는 지난주 게시판에 페이징, 검색, 댓글 기능을 추가했다. 제공된 화면과 테스트 글 105개를 활용해 글이 많아졌을 때의 조회 흐름을 확인했다.

- `Pageable`과 `Page`로 게시글을 최신순 10개씩 조회하고 페이지 번호 표시
- JPQL로 제목·내용을 검색하고, 페이지를 이동해도 검색어 유지
- `Comment`를 게시글·회원과 연결해 댓글 작성과 삭제 구현
- 댓글은 1~500자로 제한하고, 작성자 또는 관리자만 삭제 가능
- 댓글 등록 후 리다이렉트해 새로고침으로 중복 등록되는 문제 방지
- 글 삭제 시 댓글도 함께 삭제하고, 글·댓글을 작성한 회원은 삭제 제한

## 48~49페이지 과제

- `/board/my`에서도 로그인한 본인의 글만 10개씩 조회하도록 페이징했다. 다음 페이지의 주소도 `/board/my?page=1`로 유지된다.
- 검색 범위를 ‘제목+내용 / 작성자’ 중 선택하도록 추가했다. 작성자 검색은 회원의 이름을 기준으로 하며, 페이지를 옮겨도 `type=writer`와 검색어가 유지된다.

서버 실행 후 [게시판](http://localhost:8080/board)에서 확인할 수 있다. 테스트 글은 전체 105개가 11페이지로 나뉘고, ‘스터디’ 검색 결과는 13개로 2페이지에 표시된다.

## 느낀 점

필요한 글만 DB에서 가져오면 한 화면에 모든 글을 출력할 필요가 없다는 것을 알게 됐다. 검색어와 검색 범위를 다음 페이지에도 전달해야 같은 결과를 볼 수 있다는 점과, 외래 키로 연결된 데이터를 삭제할 때 순서와 정책을 정해야 한다는 점을 배웠다.

---

# 자바웹프로그래밍 11주차

> 2026년 11월 18일
>
> 20231145 신동우

## 이번 주 실습 내용

이번 수업에서는 기존 게시판을 특강·스터디 모집글로 확장하고, 포스터 업로드와 신청 바구니를 만들었다. 신청 과정에서 일부만 저장되는 문제를 트랜잭션으로 해결했다.

- 정원을 입력하면 모집글, 비워 두면 일반 글로 저장하고 남은 자리 계산
- `multipart/form-data`로 포스터를 업로드하고, 이미지 형식과 5MB 용량 제한 검사
- 파일은 UUID 이름으로 `uploads/`에 저장하고 GitHub 업로드에서 제외
- 세션의 `LinkedHashSet`에 모집글 번호를 담아 순서를 유지하고 중복 담기 방지
- `Enrollment`에 신청 내역을 저장하고, 이미 신청했거나 마감된 모집글은 확정 제한
- `@Transactional`로 신청 내역 저장과 인원 증가를 묶어 하나라도 실패하면 전체 롤백

## 47~48페이지 과제

- 본인 신청만 취소할 수 있게 하고, 신청 내역 삭제와 인원 감소를 한 트랜잭션으로 처리했다. 인원은 `save()` 없이 변경 감지로 반영하며, 마감된 모집글도 취소 후 다시 모집할 수 있다.
- 신청자가 있는 모집글과 신청 내역이 있는 회원은 삭제를 막고 안내 메시지를 표시했다. 회원 삭제 API는 400으로 응답한다.
- 신청자가 없는 글은 삭제할 수 있고, DB 삭제가 확정된 뒤 포스터 파일도 정리하도록 했다.

로그인 후 [게시판](http://localhost:8080/board)에서 모집글을 [신청 바구니](http://localhost:8080/cart)에 담아 확인할 수 있다. 전체 테스트 52개로 신청·취소, 권한 검사, 롤백과 파일 정리를 검증했다.

## 느낀 점

신청 내역과 인원 수를 따로 저장하면 중간에 실패했을 때 데이터가 어긋날 수 있다는 것을 알게 됐다. 여러 작업을 트랜잭션으로 묶는 이유를 이해했고, 파일은 DB 롤백으로 복구되지 않으므로 삭제 시점도 따로 고려해야 한다는 점을 배웠다.

---

# 자바웹프로그래밍 12주차

> 2026년 11월 25일
>
> 20231145 신동우

## 이번 주 실습 내용

이번 수업에서는 지난주 신청 기능에 WebSocket과 STOMP를 연결했다. 다른 사람이 신청하면 새로고침 없이 남은 자리가 바뀌고, 글쓴이에게 신청 알림이 전달되도록 했다.

- `/ws`로 실시간 연결을 열고, 게시판과 신청 바구니에 연결 상태 표시
- `/topic/seats`로 신청 인원·남은 자리·진행 막대·마감 표시 갱신
- `/user/queue/notifications`로 글쓴이에게만 알림을 보내고, 종 배지와 알림 클릭 시 글 이동 구현
- `SeatMessage`, `Notification`을 `record`로 만들고 서비스에서 이벤트 발행
- `@TransactionalEventListener`의 `AFTER_COMMIT`으로 DB 저장이 확정된 뒤에만 전송해 롤백 시 잘못된 알림 방지

## 35~36페이지 과제

- 신청 취소 시 남은 자리를 실시간으로 늘리고 글쓴이에게 취소 알림을 보냈다. 마감된 모집글도 취소 후 ‘모집 중’으로 바뀌고 신청 버튼이 다시 활성화된다.
- 댓글 작성 시 글쓴이에게 알림을 보내도록 했다. `CommentService.write()`의 `@Transactional`을 유지해 저장 성공 후 전송하며, 내 글에 내가 신청·취소·댓글을 남긴 경우에는 개인 알림을 보내지 않는다.

실제 WebSocket 연결과 전체 테스트 58개로 자리 갱신, 개인 알림 구분, 취소와 롤백을 확인했다. [게시판](http://localhost:8080/board)과 [신청 바구니](http://localhost:8080/cart)에서 확인할 수 있으며, 이번 알림은 접속 중인 화면에 실시간으로 전달하는 방식이다.

## 느낀 점

DB가 롤백돼도 이미 보낸 알림은 되돌릴 수 없다는 점이 가장 기억에 남았다. 이벤트를 발행하는 시점과 실제 전송 시점을 나누면 화면과 DB의 값이 어긋나는 문제를 막을 수 있다는 것을 배웠다.

---

# 자바웹프로그래밍 13주차

> 2026년 12월 2일
>
> 20231145 신동우

## 이번 주 실습 내용

이번 수업에서는 여러 사람이 동시에 신청할 때 발생하는 정원 초과와 중복 신청 문제를 다뤘다. 제공된 실험 화면으로 요청을 동시에 보내고, DB 잠금과 제약으로 신청 인원을 정확하게 관리하도록 했다.

- `POST /api/enrollments`와 Basic 인증으로 바구니 없이 신청하는 API 구현
- `@Lock(PESSIMISTIC_WRITE)`로 모집글을 잠그고 최신 인원을 확인해 정원 초과 방지
- 회원·모집글 조합의 `UNIQUE` 제약으로 중복 신청을 막고, 마감·중복 요청은 409와 안내 메시지로 응답
- 신청 취소에도 같은 잠금을 적용해 동시 신청·취소 시 인원 수가 어긋나지 않도록 처리

## 33페이지 과제와 테스트 결과

F·G를 서로 반대 순서로 신청하면 각 요청이 상대의 잠금을 기다리는 교착 상태가 생길 수 있다. `TreeSet`으로 모집글 번호를 정렬해 항상 같은 순서로 잠그도록 바꿨다.

| 동시 요청 | 성공 | 거절 | 서버 오류 |
|---|---:|---:|---:|
| 정원 1명에 30명 신청 | 1 | 29 | 0 |
| 정원 5명에 30명 신청 | 5 | 25 | 0 |
| 같은 회원이 5번 신청 | 1 | 4 | 0 |
| F·G 순서를 섞어 30명 신청 | 30 | 0 | 0 |

전체 테스트 67개가 통과했고, 브라우저에서도 F·G 역순 신청 30명 모두 성공했다. DB의 신청 인원과 실제 신청 내역도 각각 30명으로 일치하고 중복은 없었다. 로그인 후 [동시 신청 실험](http://localhost:8080/rush.html)에서 확인할 수 있다.

## 느낀 점

한 명씩 테스트할 때 정상이어도 동시에 요청하면 다른 결과가 나올 수 있다는 점을 배웠다. 트랜잭션만으로 모든 문제가 해결되는 것은 아니며, DB 잠금과 중복 제약을 함께 사용하고 잠그는 순서도 맞춰야 한다는 것을 이해했다.

---

## 기말 제출 전 점검

2~7주차와 9~13주차 강의자료를 다시 확인하고 화면 연결과 모바일 표시를 보완했다. 모집글에서 동시 신청 실험으로 바로 이동할 수 있고, 일반 회원도 로그인 후 사용할 수 있다. 전체 테스트 67개가 통과했다.

3주차 Lighthouse 과제는 PC 88점, 모바일 67점으로 측정했다. 주요 원인은 렌더링을 막는 CSS·폰트 요청과 큰 프로필 이미지였다. 실행을 위한 [로컬 설정 예제](application-local.properties.example)와 [13주차 초기 데이터 SQL](docs/sql/week13-concurrency.sql)도 추가했다.

기존 주차별 실습 기록을 유지하며, 각 주차의 변경 내용은 Git 커밋 이력으로 확인할 수 있다.
