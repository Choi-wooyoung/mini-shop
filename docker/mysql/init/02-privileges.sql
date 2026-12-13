-- ==========================================
-- [STEP 6-5 | 추가]
-- 애플리케이션 계정 권한 제한
-- ==========================================

-- REVOKE:
-- 기존에 부여된 권한 제거
REVOKE ALL PRIVILEGES, GRANT OPTION
    FROM 'mini_shop_app'@'%';

-- GRANT:
-- 애플리케이션에 필요한 데이터 처리 권한만 부여
--
-- \_ : 데이터베이스 이름의 밑줄을
-- 와일드카드가 아닌 실제 문자로 처리
GRANT SELECT, INSERT, UPDATE, DELETE
      ON `mini\_shop`.*
          TO 'mini_shop_app'@'%';