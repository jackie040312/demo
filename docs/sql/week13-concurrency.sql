-- 실행 전: spring DB를 만들고, 회원가입한 admin 계정에 ADMIN 권한을 부여한다.
-- 기존 회원 비밀번호나 신청 내역을 변경하지 않는 초기 데이터 스크립트다.
USE spring;
SET NAMES utf8mb4;

-- [13주차 제공] 동시 신청 실험 (단계 0 에서 한 번 실행) — MySQL 확장에서 실행

-- ① 테스트 회원 30명 : user01 ~ user30 (비밀번호 모두 1234, 이미 있으면 건너뜀)
INSERT IGNORE INTO member (username, password, name, role)
WITH RECURSIVE n AS (SELECT 1 AS i UNION ALL SELECT i + 1 FROM n WHERE i < 30)
SELECT CONCAT('user', LPAD(i, 2, '0')),
       '$2a$10$NVoiGbQTms7n8bJ2PZszWuUg7c333QXBefQL7fyD4EoslBooOBS4m',
       CONCAT('테스트', LPAD(i, 2, '0')), 'USER'
FROM n;

-- ② 실험용 모집글 4개 : 관리자(admin) 이름으로 D (정원 1명), E (정원 5명), F · G (정원 30명, 연습문제 1)
INSERT INTO posts (title, content, member_id, created_at, view_count, capacity, applied_count)
SELECT t.title, t.content, m.id, NOW(), 0, t.capacity, 0
FROM member m
JOIN (
    SELECT '[13주차] 모집글 D - 선착순 1명 특강' AS title, '단 1명만 모집합니다. 30명이 동시에 신청하면?' AS content, 1 AS capacity
    UNION ALL SELECT '[13주차] 모집글 E - 선착순 5명 스터디', '5명까지 모집합니다. 30명이 동시에 신청하면?', 5
    UNION ALL SELECT '[13주차] 모집글 F - 연습 (정원 30명)', '연습문제 1 : G 와 함께 신청합니다.', 30
    UNION ALL SELECT '[13주차] 모집글 G - 연습 (정원 30명)', '연습문제 1 : F 와 함께 신청합니다.', 30
) t
WHERE m.username = 'admin'
  AND NOT EXISTS (SELECT 1 FROM posts p WHERE p.title = t.title AND p.member_id = m.id);

-- ③ 확인 : 정원 · 신청 인원(applied_count) · 실제 신청 내역 수 · 중복 신청 수
SELECT p.id, p.title, p.capacity AS 정원, p.applied_count AS 신청인원,
       (SELECT COUNT(*) FROM enrollments e WHERE e.post_id = p.id) AS 실제신청,
       (SELECT COUNT(*) - COUNT(DISTINCT e.member_id) FROM enrollments e WHERE e.post_id = p.id) AS 중복
FROM posts p
WHERE p.title LIKE '[13주차]%';


-- 회원·모집글 조합의 중복 방지 인덱스 확인
SHOW INDEX FROM enrollments WHERE Non_unique = 0 AND Key_name <> 'PRIMARY';
