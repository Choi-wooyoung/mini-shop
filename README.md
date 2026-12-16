<div align="center">

# 🛒 MINI SHOP

**주문·재고·인증의 정합성부터 실제 서버 배포까지 구현한 풀스택 쇼핑몰**

Spring Boot · React · MySQL · Redis · Docker · AWS EC2

<img alt="Java 21" src="https://img.shields.io/badge/Java-21-E76F00?style=flat-square">
<img alt="Spring Boot" src="https://img.shields.io/badge/Spring_Boot-6DB33F?style=flat-square&logo=springboot&logoColor=white">
<img alt="React" src="https://img.shields.io/badge/React-20232A?style=flat-square&logo=react&logoColor=61DAFB">
<img alt="MySQL" src="https://img.shields.io/badge/MySQL-8.4-4479A1?style=flat-square&logo=mysql&logoColor=white">
<img alt="Redis" src="https://img.shields.io/badge/Redis-7-DC382D?style=flat-square&logo=redis&logoColor=white">
<img alt="Docker" src="https://img.shields.io/badge/Docker-2496ED?style=flat-square&logo=docker&logoColor=white">
<img alt="AWS EC2" src="https://img.shields.io/badge/AWS-EC2-FF9900?style=flat-square">

[프로젝트 소개](#overview) · [시스템 아키텍처](#architecture) · [핵심 구현](#features) · [성능 개선](#performance) · [서비스 화면](#screenshots) · [배포 및 실행](#deployment)

</div>

---

<a name="overview"></a>

## 🎯 프로젝트 소개

상품 조회, 주문 및 취소, 재고 관리, 회원 인증, 관리자 매출 통계를 구현한 개인 프로젝트입니다.

단순한 CRUD에 그치지 않고 **데이터 정합성, 중복 요청 방지, 성능 개선, 권한 제어, 배포 환경 구성**까지 학습하고 직접 검증하는 것을 목표로 했습니다.

<table>
  <tr>
    <td align="center" width="33%"><b>주문·재고 정합성</b><br>트랜잭션 · 동시성 · 멱등성</td>
    <td align="center" width="33%"><b>조회 성능 개선</b><br>Fetch Join · 인덱스 · Redis</td>
    <td align="center" width="33%"><b>실제 서버 배포</b><br>Docker Compose · AWS EC2</td>
  </tr>
</table>

| 구분 | 내용 |
| --- | --- |
| 개발 형태 | 개인 학습 프로젝트 (1인) |
| 사용자 | 일반 회원(USER), 관리자(ADMIN) |
| 주요 관심사 | 백엔드 설계, 주문 처리, DB 최적화, 인증·인가, 배포 |
| 배포 환경 | AWS EC2 · Ubuntu 24.04 LTS · Docker Compose |
| 배포 검증 | 2026.12.16, EC2 환경에서 기능 및 컨테이너 동작 확인 |

---

<a name="architecture"></a>

## 🏗 시스템 아키텍처

<p align="center">
  <img src="docs/images/architecture.png" alt="Mini Shop 시스템 아키텍처: Windows PC에서 SSH 터널을 통해 EC2의 Nginx, Spring Boot, MySQL, Redis와 연결되는 구조" width="100%">
</p>

**서비스 요청 흐름**

1. 브라우저에서 접속하면 Nginx가 빌드된 React 화면을 제공합니다.
2. React의 API 요청은 Nginx 리버스 프록시를 통해 Spring Boot로 전달됩니다.
3. Spring Boot는 비즈니스 로직과 JWT 기반 인증·인가를 처리합니다.
4. MySQL은 회원·상품·주문 등의 데이터를 저장하고, Redis는 상품 조회 캐시와 액세스 토큰 블랙리스트에 사용됩니다.
5. 네 개의 서비스를 Docker Compose로 구성하고, AWS EC2의 Ubuntu 환경에서 실행했습니다.

> **배포 방식:** 실제 EC2 서버에 배포하고 SSH 포트 포워딩으로 브라우저에서 접속했습니다. 프론트엔드 포트는 서버의 loopback 주소에 연결되며, 백엔드·MySQL·Redis 포트는 외부에 직접 공개하지 않았습니다. 공개 도메인 및 HTTPS 운영은 후속 과제입니다.

---

## 🛠 기술 스택

| 영역 | 기술 | 사용 목적 |
| --- | --- | --- |
| Backend | Java 21, Spring Boot, Gradle | REST API 및 비즈니스 로직, 빌드 |
| Security | Spring Security, JWT, BCrypt | 인증·인가, 토큰 관리, 비밀번호 해시 |
| Persistence | Spring Data JPA, Hibernate | 도메인 및 일반 데이터 처리 |
| SQL | MyBatis, JdbcTemplate | 매출 집계 SQL, 주문 요청 중복 제어 |
| Database | MySQL 8.4 | 관계형 데이터 저장, 제약조건 및 인덱스 |
| Cache | Redis 7 | 상품 조회 캐시, 로그아웃 토큰 차단 |
| Frontend | React, Vite | 사용자 및 관리자 화면 |
| Infrastructure | Docker, Docker Compose, Nginx | 컨테이너 배포 및 리버스 프록시 |
| Cloud | AWS EC2, Ubuntu, SSH | 원격 서버 구성 및 배포 |
| Test / VCS | JUnit 5, Git, GitHub | 도메인 테스트 및 버전 관리 |

---

<a name="features"></a>

## 🔑 핵심 구현

| 기능 | 구현 내용 |
| --- | --- |
| 회원 및 인증 | 회원가입, 로그인, 액세스 토큰 및 리프레시 토큰, 로그아웃, USER/ADMIN 권한 분리 |
| 상품 관리 | 상품 등록·수정·조회, 가격 및 재고 유효성 검증, 상품 조회 캐시 |
| 주문 처리 | 주문 금액 계산, 재고 차감, 주문 상세·목록 조회, 주문 취소 및 재고 복구 |
| 중복 주문 제어 | 회원 ID와 요청 키를 이용한 멱등성 처리, 동일 주문 요청의 중복 생성 방지 |
| 매출 통계 | 전체 매출, 유효 주문 수, 일별·상품별 매출 및 기간 조회, 취소 주문 제외 |
| 배포 | 백엔드·프론트엔드 이미지 빌드, DB 초기화, 환경변수 분리, 컨테이너 실행 및 상태 확인 |

### 주요 설계 결정

**주문과 재고의 일관성**

- 주문 생성과 재고 차감을 하나의 트랜잭션으로 처리하고, 주문 취소 시 재고를 복구합니다.
- 상품의 `version` 필드를 활용하는 낙관적 락(Optimistic Lock)으로 동시 수정 충돌을 제어합니다.
- `order_items`에 상품명과 주문 당시 단가를 저장하여 이후 상품 정보가 변경되어도 주문 이력을 유지합니다.

**중복 요청 방지**

- `order_requests`의 (member_id, request_key) 복합 기본 키와 요청 내용을 이용해 주문 요청을 관리합니다.
- 동일 요청의 재전송과 다른 내용의 키 재사용을 구분하도록 설계했습니다.

**인증과 권한**

- 비밀번호는 평문 대신 해시로 저장하고, JWT와 Spring Security를 이용해 접근을 제어합니다.
- 리프레시 토큰은 해시를 저장하며, 로그아웃한 액세스 토큰은 Redis 블랙리스트로 관리합니다.
- 관리자 기능과 일반 회원 기능을 분리했습니다.

**목적에 따른 데이터 접근 방식**

- **JPA:** 회원, 상품, 주문 등 엔티티 중심 처리
- **MyBatis:** 일별·상품별 통계 등 집계 SQL
- **JdbcTemplate:** 주문 요청 키 관리 등 명시적인 SQL 처리

---

<a name="performance"></a>

## ⚡ 성능 개선

조회 시 발생하는 불필요한 SQL과 데이터베이스 부하를 줄이는 과정까지 직접 실습했습니다.

| 개선 항목 | 개선 전 | 개선 후 | 관찰 결과 |
| --- | ---: | ---: | --- |
| 주문 조회 Fetch Join | 54회 SQL | 1회 SQL | N+1 조회 제거 |
| Fetch Join 응답 시간 | 160.14ms | 47.27ms | 약 70.5% 감소 (측정 환경 기준) |
| 주문 조회 페이지 분할 | 전체 조회 | 페이지 단위 조회 | 필요한 주문만 읽도록 제한 |
| 복합 인덱스 | 40.585ms | 3.729ms | DB 실행시간 중앙값 약 90.8% 감소 |
| 상품 조회 Redis 캐시 | 반복 DB 접근 | 반복 조회 시 캐시 사용 | 연속 10회 요청에서 SQL 1회 관찰 |

<details>
<summary><b>실험 설계 및 결과를 자세히 보기</b></summary>

<br>

| 실험 | 측정값 | 조건 및 해석 |
| --- | --- | --- |
| Fetch Join 적용 | 160.14ms → 47.27ms (약 70.5% 감소) | 주문 53건 조회 과정에서 기록한 응답 시간. SQL 호출 수 감소를 함께 확인 |
| 페이지 분할 | 47.27ms → 34.825ms | 전체 53건에서 10건 단위 조회로 조회 범위를 변경. 반환 데이터량이 달라 단순 성능 비교에는 한계가 있음 |
| 복합 인덱스 | 40.585ms → 3.729ms (중앙값, 약 90.8% 감소) | 약 10만 건의 주문 데이터 중 조건에 해당하는 763건 조회. 각각 5회 실행한 DB 실험으로 웹 전체 응답시간과는 다름 |
| Redis 상품 조회 | 동일 상품 GET 10회 중 SQL 1회 | 연속 조회 실습에서 DB 접근 감소를 확인. 별도의 응답시간 감소율은 측정하지 않음 |

위 수치는 학습 환경의 특정 실험 결과이며 운영 환경의 성능을 보장하지 않습니다. 재현 가능한 성능 테스트와 통합 테스트 확대는 후속 과제입니다.

</details>

---

## 🗄 데이터베이스 ERD

Entity Relationship Diagram(ERD)은 테이블과 테이블 사이의 관계를 보여주는 구조도입니다.

<p align="center">
  <img src="docs/images/erd.png" alt="MySQL ERD: members, products, orders, order_items, order_requests, refresh_tokens의 기본 키와 외래 키 관계" width="100%">
</p>

| 테이블 | 역할 |
| --- | --- |
| members | 회원 정보 및 권한 |
| products | 상품·가격·재고·버전 |
| orders | 주문 총액 및 주문·취소 상태 |
| order_items | 주문 시점의 상품명, 단가, 수량 |
| order_requests | 멱등성 키, 요청 내용 및 연결된 주문 |
| refresh_tokens | 리프레시 토큰 해시 및 만료 정보 |

**DB 설계 포인트:** 외래 키로 참조 무결성을 유지하고 가격·재고·수량·상태에 제약조건을 적용했습니다. 주문 검색에는 (status, created_at), 회원별 주문 조회에는 (member_id, id) 복합 인덱스를 구성했습니다.

---

<a name="screenshots"></a>

## 📸 서비스 화면

아래 이미지는 실제 EC2 배포 환경에서 확인한 기능입니다. 상품명, 주문 금액, 매출액은 모두 **기능 검증을 위한 테스트 데이터**입니다.

<table>
  <tr>
    <td width="50%" align="center"><b>상품 목록 · 일반 회원</b></td>
    <td width="50%" align="center"><b>상품 상세 · 수량 및 예상 금액 계산</b></td>
  </tr>
  <tr>
    <td><img src="docs/images/product-list.png" alt="일반 회원의 키보드 상품 목록" width="100%"></td>
    <td><img src="docs/images/product-detail.png" alt="키보드 주문 수량 2개와 예상 주문 금액 70,000원" width="100%"></td>
  </tr>
  <tr>
    <td align="center"><b>주문 완료 · 재고 차감</b></td>
    <td align="center"><b>주문 내역 · 완료 및 취소 상태</b></td>
  </tr>
  <tr>
    <td><img src="docs/images/order-success.png" alt="그래픽카드 주문 완료 및 재고 4개 확인" width="100%"></td>
    <td><img src="docs/images/order-history.png" alt="주문 완료 1건과 취소 5건이 표시된 주문 내역" width="100%"></td>
  </tr>
  <tr>
    <td align="center"><b>관리자 상품 등록</b></td>
    <td align="center"><b>관리자 매출 요약 및 기간 조회</b></td>
  </tr>
  <tr>
    <td><img src="docs/images/admin-product.png" alt="관리자 상품 등록 화면" width="100%"></td>
    <td><img src="docs/images/sales-summary.png" alt="관리자 매출 통계: 유효 주문 1건, 테스트 매출 16,000,000원" width="100%"></td>
  </tr>
</table>

<details>
<summary><b>주문 취소 상세 및 일별·상품별 매출 통계 더 보기</b></summary>

<br>

**주문 취소 상세**

<img src="docs/images/order-canceled.png" alt="주문 취소 상태와 취소 일시, 주문 상품 상세" width="100%">

**일별 및 상품별 매출 통계**

<img src="docs/images/sales-analysis.png" alt="일별 집계와 상품별 총 판매 수량 및 매출액" width="100%">

</details>

---

<a name="deployment"></a>

## 🚀 배포 및 실행

### AWS EC2 배포 과정

| 단계 | 수행 내용 |
| --- | --- |
| 1. 서버 | EC2 Ubuntu 인스턴스 생성, SSH 키로 접속 |
| 2. 환경 | Git 및 Docker Engine, Docker Compose 설치 |
| 3. 소스 | GitHub에서 읽기 전용 Deploy key를 이용해 프로젝트 복제 |
| 4. 설정 | 서버 전용 .env 생성, 비밀키·DB 및 Redis 비밀번호 관리 |
| 5. 빌드 | 백엔드 JAR 및 React 정적 파일을 멀티 스테이지 Dockerfile로 빌드 |
| 6. 실행 | Compose로 frontend, backend, mysql, redis 실행 |
| 7. 검증 | 컨테이너 상태, HTTP 200, 상품 등록·조회·주문·취소·매출 확인 |

**EC2에서 실행한 docker compose ps 결과 (실제 캡처)**

<img src="docs/images/deployment-containers.png" alt="AWS EC2에서 backend, frontend, mysql, redis 컨테이너가 실행 중이며 backend, mysql, redis가 healthy 상태" width="100%">

백엔드·MySQL·Redis의 헬스 체크 및 프론트엔드 실행을 확인했고, EC2 내부에서 `curl -I http://127.0.0.1:8081` 및 `curl -i http://127.0.0.1:8081/api/products` 요청이 HTTP 200으로 응답했습니다.

### 로컬 실행

프로젝트 루트에서 Docker 및 Docker Compose를 사용합니다.

1. .env.example을 참고하여 .env를 생성합니다. 기존 .env가 있다면 덮어쓰지 않습니다.
2. MYSQL_ROOT_PASSWORD, MINISHOP_DB_PASSWORD, MINISHOP_JWT_SECRET, MINISHOP_REDIS_PASSWORD에 각각 안전한 값을 설정합니다. JWT 비밀키는 최소 32바이트의 난수를 Base64 인코딩해 사용합니다. 실제 비밀번호와 .env는 Git에 올리지 않습니다.
3. 프로젝트를 빌드하고 실행합니다.

```bash
docker compose up -d --build
docker compose ps
```

브라우저에서 **http://localhost:8081** 접속.

```bash
# 서비스 중지 (기존 데이터 볼륨 유지)
docker compose stop

# 기존 서비스 다시 시작
docker compose up -d
```

처음 생성한 DB 볼륨에는 초기 스키마가 적용됩니다. 로컬 DB와 EC2 DB는 별도의 데이터이며, 서버에서 테스트한 주문은 로컬에 자동으로 복제되지 않습니다.

---

## 📁 프로젝트 구조

```text
mini-shop/
├── docker/
│   └── mysql/init/01-schema.sql      # DB 초기화 스키마
├── frontend/                        # React · Nginx · Dockerfile
├── gradle/                          # Gradle Wrapper
├── src/
│   ├── main/
│   │   ├── java/com/example/minishop/
│   │   │   ├── config/              # 설정
│   │   │   ├── controller/          # REST API
│   │   │   ├── domain/              # 엔티티 및 도메인
│   │   │   ├── dto/                 # 요청·응답 객체
│   │   │   ├── exception/           # 예외 처리
│   │   │   ├── mapper/              # MyBatis
│   │   │   ├── repository/          # 데이터 접근
│   │   │   ├── security/            # JWT·인증 보안
│   │   │   └── service/             # 비즈니스 로직
│   │   └── resources/               # 환경 설정 및 SQL 매퍼
│   └── test/                       # 테스트
├── docs/images/                     # 실행 화면 및 구조도
├── Dockerfile                       # Spring Boot 이미지
├── compose.yaml                     # 전체 서비스 구성
├── .env.example                     # 환경변수 예시
└── README.md
```

---

## ✅ 검증 및 앞으로의 개선

| 확인한 항목 | 결과 |
| --- | --- |
| 상품 도메인 테스트 | JUnit 단위 테스트 수행 |
| 사용자·관리자 인증 | 서로 다른 메뉴와 권한으로 로그인 확인 |
| 상품 등록 및 조회 | 관리자 등록 후 일반 회원 조회 확인 |
| 주문·취소 | 주문 완료, 취소 상태 및 재고 변화 확인 |
| 매출 통계 | 취소 주문을 제외한 유효 주문 1건 집계 확인 |
| EC2 배포 | 네 개 컨테이너 실행 및 상품 API 정상 응답 확인 |

다음 학습 목표:

- [ ] 주문·동시성·인증 통합 테스트 확대
- [ ] Flyway를 이용한 DB 스키마 버전 관리
- [ ] GitHub Actions 기반 CI/CD 자동화
- [ ] 공개 서비스용 HTTPS 및 보안·운영 설정

---

<div align="center">

**MINI SHOP**

기능 구현에서 끝내지 않고, 데이터가 저장되고 요청이 전달되며 서비스가 실행되는 전체 흐름을 학습했습니다.

</div>
