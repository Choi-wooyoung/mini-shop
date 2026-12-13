-- ==========================================
-- [STEP 6-4-1 | 추가]
-- Mini Shop 데이터베이스 초기화 SQL
-- ==========================================

-- IF NOT EXISTS:
-- 데이터베이스가 존재하지 않을 때만 생성
CREATE DATABASE IF NOT EXISTS mini_shop
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

-- 이후 SQL에서 사용할 데이터베이스 지정
USE mini_shop;


-- ==========================================
-- 1. 회원 테이블
-- ==========================================

CREATE TABLE members (
                         id BIGINT NOT NULL AUTO_INCREMENT,
                         email VARCHAR(254) NOT NULL,
                         password_hash VARCHAR(255) NOT NULL,
                         name VARCHAR(50) NOT NULL,
                         role VARCHAR(20) NOT NULL DEFAULT 'USER',
                         created_at DATETIME(6) NOT NULL,

                         PRIMARY KEY (id),

    -- UNIQUE KEY:
    -- 동일한 이메일로 중복 가입하는 것을 방지
                         UNIQUE KEY email (email),

    -- CHECK:
    -- USER와 ADMIN 이외의 권한 저장 방지
                         CONSTRAINT chk_member_role
                             CHECK (role IN ('USER', 'ADMIN'))

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;


-- ==========================================
-- 2. 상품 테이블
-- ==========================================

CREATE TABLE products (
                          id BIGINT NOT NULL AUTO_INCREMENT,
                          name VARCHAR(100) NOT NULL,
                          price INT NOT NULL,
                          stock_quantity INT NOT NULL DEFAULT 0,
                          description VARCHAR(500) DEFAULT NULL,

    -- 낙관적 락에 사용하는 버전
                          version BIGINT NOT NULL DEFAULT 0,

                          PRIMARY KEY (id),

    -- 가격이 음수가 되는 것을 방지
                          CONSTRAINT chk_product_price
                              CHECK (price >= 0),

    -- 재고가 음수가 되는 것을 방지
                          CONSTRAINT chk_product_stock
                              CHECK (stock_quantity >= 0)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;


-- ==========================================
-- 3. 주문 테이블
-- ==========================================

CREATE TABLE orders (
                        id BIGINT NOT NULL AUTO_INCREMENT,
                        member_id BIGINT NOT NULL,
                        total_amount BIGINT NOT NULL,
                        status VARCHAR(20) NOT NULL DEFAULT 'ORDERED',
                        created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        canceled_at DATETIME DEFAULT NULL,

                        PRIMARY KEY (id),

    -- 매출 통계 조회에 사용하는 복합 인덱스
    -- 주문 상태 및 주문 날짜 조건의 조회 성능 개선
                        KEY idx_orders_status_created_at (
        status,
        created_at
    ),

    -- 회원별 주문 목록 및 페이지네이션에 사용하는 인덱스
                        KEY idx_orders_member_id_id (
        member_id,
        id
    ),

    -- FOREIGN KEY:
    -- 존재하는 회원만 주문을 등록할 수 있도록 제한

    -- ON DELETE RESTRICT:
    -- 주문 내역이 존재하면 해당 회원 삭제를 제한
                        CONSTRAINT fk_orders_member
                            FOREIGN KEY (member_id)
                                REFERENCES members (id)
                                ON DELETE RESTRICT,

    -- 주문 금액이 음수가 되는 것을 방지
                        CONSTRAINT chk_order_amount
                            CHECK (total_amount >= 0),

    -- 정의되지 않은 주문 상태 저장 방지
                        CONSTRAINT chk_order_status
                            CHECK (status IN ('ORDERED', 'CANCELED'))

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;


-- ==========================================
-- 4. 주문 상품 테이블
-- ==========================================

CREATE TABLE order_items (
                             id BIGINT NOT NULL AUTO_INCREMENT,
                             order_id BIGINT NOT NULL,
                             product_id BIGINT NOT NULL,

    -- 주문 당시 상품명과 가격을 별도로 저장
    -- 현재 상품 정보가 변경되어도 주문 내역 유지
                             product_name VARCHAR(100) NOT NULL,
                             quantity INT NOT NULL,
                             unit_price INT NOT NULL,

                             PRIMARY KEY (id),

    -- 주문 및 상품 외래키에 사용하는 인덱스
                             KEY fk_order_item_order (order_id),
                             KEY fk_order_item_product (product_id),

                             CONSTRAINT fk_order_item_order
                                 FOREIGN KEY (order_id)
                                     REFERENCES orders (id)
                                     ON DELETE RESTRICT,

    -- 주문 상품에서 참조 중인 상품의 삭제 제한
                             CONSTRAINT fk_order_item_product
                                 FOREIGN KEY (product_id)
                                     REFERENCES products (id)
                                     ON DELETE RESTRICT,

                             CONSTRAINT chk_order_item_price
                                 CHECK (unit_price >= 0),

                             CONSTRAINT chk_order_item_quantity
                                 CHECK (quantity > 0)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;


-- ==========================================
-- 5. 주문 멱등성 테이블
-- ==========================================

CREATE TABLE order_requests (
                                member_id BIGINT NOT NULL,

    -- 프론트엔드에서 생성하여 전달하는 UUID
                                request_key VARCHAR(36) NOT NULL,

    -- 동일한 키에 다른 주문 내용이 전달되는지 검사
                                request_payload VARCHAR(4000) NOT NULL,

    -- 주문이 완료되면 실제 주문 번호 저장
                                order_id BIGINT DEFAULT NULL,

                                created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- 복합 기본키:
    -- 회원별로 멱등성 키를 구분
                                PRIMARY KEY (member_id, request_key),

    -- 하나의 주문 번호가 여러 요청에 연결되는 것을 방지
                                UNIQUE KEY order_id (order_id),

                                CONSTRAINT fk_order_request_order
                                    FOREIGN KEY (order_id)
                                        REFERENCES orders (id)
                                        ON DELETE RESTRICT,

                                CONSTRAINT fk_order_requests_member
                                    FOREIGN KEY (member_id)
                                        REFERENCES members (id)
                                        ON DELETE RESTRICT

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;


-- ==========================================
-- 6. Refresh Token 테이블
-- ==========================================

CREATE TABLE refresh_tokens (
                                id BIGINT NOT NULL AUTO_INCREMENT,
                                member_id BIGINT NOT NULL,

    -- Refresh Token 원본이 아닌 SHA-256 해시 저장
                                token_hash VARCHAR(64) NOT NULL,

    -- DATETIME(6):
    -- 소수점 이하 최대 6자리의 초 단위 정밀도 지원
                                expires_at DATETIME(6) NOT NULL,
                                created_at DATETIME(6) NOT NULL,

                                PRIMARY KEY (id),

    -- 토큰 해시 중복 방지
                                UNIQUE KEY token_hash (token_hash),

                                KEY fk_refresh_token_member (member_id),

    -- 만료된 토큰 조회 및 정리 작업에 활용할 인덱스
                                KEY idx_refresh_tokens_expires_at (expires_at),

    -- ON DELETE CASCADE:
    -- 회원이 삭제되면 해당 회원의 토큰도 자동 삭제
                                CONSTRAINT fk_refresh_token_member
                                    FOREIGN KEY (member_id)
                                        REFERENCES members (id)
                                        ON DELETE CASCADE

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;