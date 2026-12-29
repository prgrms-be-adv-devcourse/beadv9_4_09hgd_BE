# ARCHITECTURE.md — 공구하객단 (스드메 공동구매 웨딩 커머스)

이 문서는 [공구하객단 세미 프로젝트 기획서 1.3](semi-project-plan-v1.3.pdf) 기준으로 클로드 컨텍스트에 주입하는 **아키텍처·규칙 기준서(How)**입니다. 기획서(What)와 함께 참조하며, 코드 생성·리뷰·리팩터링 시 아래 규칙을 최우선으로 따르세요.

---

## 1. 프로젝트 및 기술 스택 (세미 기준)

- **구조**: 모듈러 모놀리스 (단일 서버, 도메인 9개). Gradle 프로젝트는 하나이고 도메인마다 패키지를 나눈다. 기획서의 "멀티 모듈"은 Gradle 모듈이 아니라 **패키지와 DB 스키마로 나누는 논리적 분리**로 정했다.
- **언어 / 프레임워크**: Java / Spring Boot *(프로젝트 `build.gradle` 버전 기준 준수)*
- **DB**: PostgreSQL (단일 DB, **도메인별 스키마 분리**, Docker 볼륨 저장). 스키마 이름은 패키지 이름과 같고, `order`만 SQL 예약어라 `orders`를 쓴다.
- **이벤트**: Spring Event (트랜잭션 **커밋 후 처리** — `@TransactionalEventListener(phase = AFTER_COMMIT)`)
- **동시성 제어**: DB 락 (공구 인원·슬롯 선점·예치금 차감)
- **배치/스케줄링**: Spring 스케줄러 (공구 마감 판정, 15분 선점 만료, 업체 처리 8일째 자동 확정, 매월 20일 정산)
- **외부 PG 연동**: 토스페이먼츠 테스트 API (예치금 충전, 카드 결제 승인·부분 취소, 판매자 정산 송금)
- **암호화**: AES-256 (복호화 필요 데이터), BCrypt (비밀번호 해시)
- **CI/CD (예정, 아직 설정 없음)**: GitHub Actions (PR마다 테스트, `main` 병합 시 배포, **모듈 경계 규칙 검사**)
- **배포**: AWS EC2 1대 (`t3.large` 이하, gp3 50GB 이하), 앱 + PostgreSQL Docker 구성 (5432 외부 비개방, SSH 터널 접속)

> **과설계 금지 (세미 범위 아님)**
> - 파이널 범위: Kafka + Outbox, Redis 분산 락, Spring Batch, ElasticSearch, 회원 모듈 별도 서버 분리, 보증금·잔금 분리 결제 및 빌링키 자동결제, SNS 가입, 메일 알림, 관리자 상품 숨김·신고, DB S3 백업
> - 세미 후순위: 예치금을 카드로 돌려받는 출금 (`POST /api/v1/wallets/me/withdrawals`)
> - 백로그: AI 챗봇·업체 채팅 문의, 업체 위치 지도, 상품 정렬

---

## 2. 모듈 구조 및 의존성 경계 (도메인 9개)

한 서버 안에 도메인별 모듈(`com.hgd.wedding` 아래 패키지)을 두되, **향후 서버 분리(MSA)를 전제로 결합도를 낮게 유지**합니다.

| 모듈(도메인) | 책임 | 담당 |
| --- | --- | --- |
| `member` | 회원, 인증/인가(통합 로그인), 판매자 프로필(사업자·위약금 규정), 관리자 입점 심사 | 김도유 |
| `product` | 상품(일반·공구)·옵션·확정가 등록/검색, 판매 중단, **상품별 리뷰** | 김다슬 |
| `reservation` | **슬롯 재고**(시작~종료 시각, 일반/공구 분리), 15분 선점, 예약 확정·일정 변경 | 백선진 |
| `cart` | 장바구니(서로 다른 업체 상품 담기, 희망 날짜·시간 선택, 서버 저장) | 백선진 |
| `groupbuy` | 공구 개설(최소·최대 인원, 1시간 단위 마감 일시), 모집 인원 관리, 마감 판정 | 백선진 |
| `order` | 주문서(`orders`), 하위 주문(`sub-order`), 이용 완료·자동 확정, 취소·무산 상태 관리 | 이지호 |
| `payment` | 예치금 지갑·충전·내역, 카드 결제/취소(토스페이먼츠), **홀딩(`payment_hold`)**, 환불 순서 처리, 원장 | 권범준 |
| `settlement` | 매월 20일 수수료 5% 일괄 공제 자동 정산, 정산서·정산 예정 금액, 판매자 PG 정보(별도 테이블) | 이성혁 |
| `notification` | 사이트 안 알림(공구 확정, 마감 임박, 일정 변경, 심사 결과 등) | 이지호 |

### 모듈 경계 강제 규칙 (CI 검사 예정, 지금은 직접 확인)
1. **DB FK 금지**: 도메인 간에는 외래키(FK) 없이 **ID 컬럼으로만 참조**한다.
2. **테이블 단일 소유**: 모든 테이블의 소유 도메인은 정확히 하나이며, 다른 도메인 Repository/Entity를 직접 참조하거나 Cross-schema JOIN을 하지 않는다.
3. **도메인 간 데이터 스냅샷**:
   - 상품은 `sellerId`만 저장하고 업체명은 `member`에서 조회한다.
   - **주문 당시의 업체명**은 `order_item`과 `sub_order`의 `seller_name_snapshot`에 저장한다. 업체가 이름을 바꿔도 지난 주문의 값은 바꾸지 않는다.
   - 주문상품 번호는 주문서를 만들 때 생성한다.
4. **통신 원칙**:
   - 즉시 응답이 필요한 조회·검증·선점(장바구니 조회, 모집·마감 확인, 15분 슬롯 선점, 상품·판매자 확인): **동기 호출**(공개 인터페이스/Facade/Port 경유)
   - 상태 변경 후속 처리: **Spring Event(커밋 후 처리)**로 비동기·느슨하게 전파

---

## 3. 도메인 간 이벤트 흐름

| 이벤트 | 발행 주체 | 수신 도메인 및 후속 처리 |
| --- | --- | --- |
| 회원가입 | `member` | `payment`: 예치금 지갑 생성 |
| 심사 결과 | `member` | `notification`: 승인·반려 사이트 알림 |
| 공구 생성 | `groupbuy` | `product`: 검색 데이터 반영 |
| 판매 중단 | `product` | `cart`/`order`/`payment`: 새 주문 막음, 관련 결제 모두 취소 |
| 결제 완료 | `payment` | `order`: 주문 확정 / `reservation`: 예약 확정 / `groupbuy`: 공구 인원 반영 / `notification`: 알림 |
| 공구 성사 | `groupbuy` | `payment`: 홀딩 확정(`CAPTURED`) / `notification`: 참여자 알림 |
| 공구 무산 | `groupbuy` | `reservation`: 슬롯 해제 / `order`: 해당 주문상품만 취소 후 환불 요청 / `notification`: 알림 |
| 환불 완료 | `payment` | `order`: 환불 상태 반영 / `notification`: 알림 |
| 이용 완료(구매 확정) | `order` | `settlement`: 정산 대상 등록 |

- **부분 무산 원칙**: `groupbuy`는 성사·무산만 판정해 이벤트로 알린다. 같은 결제에 스튜디오 공구·드레스 공구·일반 메이크업이 섞여 있을 때 드레스만 무산되면, `order`가 드레스 주문상품만 취소하고 `payment`에 환불을 요청한다(나머지 상품 유지).

---

## 4. 핵심 비즈니스 규칙 (반드시 코드에 반영)

### 4.1 상품 · 슬롯 · 판매 중단
- 같은 스드메 상품을 일반 판매와 공구로 동시 판매할 수 있으며, **슬롯은 일반과 공구가 분리**된다.
- 공구의 최소·최대 인원은 상품 등록/공구 개설 시 입력하며 **진행 중에는 변경 불가**하다.
- 판매 시작 후 **핵심 정보**(카테고리, 구성, 옵션·추가금, 정가, 환불 규정)는 잠근다. 꼭 바꿔야 하면 판매 중단 처리한다.
- **안내용 정보**(상품 설명, 상세/대표 이미지, 유의사항, 검색 키워드·태그)는 판매 중에도 수정 가능하다.
- 판매자 본인 상품은 구매할 수 없다.

### 4.2 주문서 생성 및 슬롯 15분 선점
- API: `POST /api/v1/orders` (**`Idempotency-Key: {uuid}` 헤더 필수**)
- **시간 제약**: 주문서는 **공구 마감 5분 전**까지 생성 가능, 결제는 **마감 시각**까지 가능 (남은 시간이 15분 미만이면 결제 가능 시간을 마감 시각에 맞춘다).
- **원자적 선점**: 장바구니에서 선택한 상품 중 **하나라도 선점하지 못하면 전체를 롤백**하고, `409 Conflict` (`UNAVAILABLE_ITEMS`)와 상품별 실패 사유(`SLOT_FULL` 등)를 반환한다.
- 15분 내 결제하지 않으면 스케줄러가 선점을 해제한다.

### 4.3 결제 · 홀딩 (`payment_hold`)
- 보증금 없이 **한 번에 결제**한다. 예치금은 최소 금액 없이 전액까지 사용 가능하며, 부족분은 카드로 결제한다(카드 단독 결제 가능).
- **기록 단위**: 주문서 1건당 결제 1건. 예치금·카드 결제 금액은 상품별로 나누지 않고 **주문 전체**에만 기록한다. 취소·이용 완료·위약금·정산은 **주문상품(`sub-order`) 단위**로 관리한다.
- **홀딩**: 공동구매 상품은 결제 완료 시 예치금+카드 **합산 금액 전체**를 마감까지 홀딩한다(카드 단독 결제 공구도 홀딩). 일반 상품은 결제 즉시 확정한다.
- `payment_hold` 테이블은 하위 주문마다 1행씩 두고, 홀딩액·확정액·위약금·환불액·상태를 기록한다.
  - 상태: `HELD`(마감 대기) → `CAPTURED`(성사 확정) / `RELEASED`(무산 해제) / `CANCELED`(성사 전 취소) / `REFUNDED`(확정 후 환불)

### 4.4 환불 순서 (카드 우선 → 부족분 예치금)
환불할 금액 = `취소한 주문상품 금액 - 위약금`
1. 같은 주문의 **미취소 카드 결제 금액**을 확인한다.
2. 미취소 카드 금액 >= 환불할 금액이면 **카드 부분 취소만** 하고 종료한다(예치금 변동 없음).
3. 미취소 카드 금액 < 환불할 금액이면 **남은 카드 금액을 모두 취소**하고, **카드 취소 성공 후** 부족분만 예치금으로 반환한다.
4. 카드 결제 금액이 없거나 이미 모두 취소됐으면 **전액을 예치금으로 반환**한다.
- 공구 마감 전 취소는 전액 환불한다.

### 4.5 예약 일정 변경 · 이용 완료 · 정산
- **일정 변경**: 공구 마감 전에는 구매자가 예약 가능 슬롯으로 즉시 변경(주문 취소 없음). 마감 후에는 구매자 요청 → 판매자 처리. 판매자가 일정을 못 맞추면 취소·환불한다.
- **이용 완료**: 구매자 직접 확정 또는 업체 처리 후 **8일째 스케줄러 자동 확정**.
- **정산**: 매월 **20일** 수수료 **5%** 일괄 공제 후 자동 정산 및 판매자 송금.

---

## 5. API 및 응답 규칙

기본 경로는 `/api/v1`을 사용한다.

### 공통 응답 포맷
모든 도메인의 HTTP API가 아래 형식을 쓴다. 최상위 필드는 `success`와 `data`(성공) 또는 `error`(실패)뿐이다.

성공 (`200`/`201`):
```json
{
  "success": true,
  "data": { "productId": 10 }
}
```
성공, 페이지가 있는 목록 (`page`는 0부터):
```json
{
  "success": true,
  "data": {
    "content": [{ "subOrderId": 8001, "slotStartAt": "2027-03-14T10:00:00" }],
    "page": 0,
    "size": 20,
    "totalElements": 1,
    "totalPages": 1
  }
}
```
실패 (`4xx`/`5xx`):
```json
{
  "success": false,
  "error": {
    "code": "UNAVAILABLE_ITEMS",
    "message": "주문할 수 없는 상품이 있습니다.",
    "details": [
      {
        "cartItemId": 102,
        "productName": "메이크업 C 단독",
        "reason": "SLOT_FULL"
      }
    ]
  }
}
```
- **`details`**: 항목별 사유나 추가 정보가 있을 때만 배열로 넣는다. 입력값 오류는 `{ "field": "amount", "reason": "1원 이상이어야 합니다." }` 형태로 넣는다.
- **공통 에러 코드**: 입력값 오류 `400 INVALID_INPUT`, 토큰 없음·만료 `401 UNAUTHORIZED`, 권한 없음 `403 FORBIDDEN`. 더 구체적인 사유는 도메인별 코드(`SLOT_FORBIDDEN` 등)를 쓴다.
- **시각**: 한국 시간을 `2027-03-14T10:00:00`처럼 오프셋 없이 보낸다.
- **삭제**: `204 No Content`로 응답하고 본문은 없다.
- **적용하지 않는 곳**: 도메인 간 내부 호출(`Facade`/`Port`)과 PG 웹훅 응답.

### 주요 엔드포인트 (대표)
- `member`: `POST /api/v1/auth/signup`, `POST /api/v1/auth/login`, `POST /api/v1/auth/token/reissue`, `POST /api/v1/members/me/seller-profile`, `POST /api/v1/admin/seller-profiles/{id}/approve` (`/reject`)
- `product`: `GET /api/v1/products`, `GET /api/v1/products/{productId}`, `POST /api/v1/products/seller`
- `reservation`: `POST /api/v1/seller/products/{productId}/slots`, `GET /api/v1/products/{productId}/slots`, `POST /api/v1/members/me/reservations/{id}/schedule-changes`, `PATCH /api/v1/seller/reservations/{id}/schedule`
- `groupbuy`: `POST /api/v1/seller/groupbuys`, `GET /api/v1/groupbuys/{groupbuyId}`
- `cart`: `POST /api/v1/cart-items`
- `order`: `POST /api/v1/orders`, `POST /api/v1/orders/{orderId}/payments`, `POST /api/v1/sub-orders/{id}/cancel`, `POST /api/v1/seller/sub-orders/{id}/usage-complete`, `POST /api/v1/sub-orders/{id}/usage-confirm`
- `payment`: `POST /api/v1/wallets/me/charges` (`/confirm`), `GET /api/v1/wallets/me`, `POST /api/v1/wallets/me/withdrawals` (후순위)
- `settlement`: `GET /api/v1/settlement/expected`, `GET /api/v1/settlement`

---

## 6. 민감 데이터 암호화 및 보안 규칙

- **AES-256 (복호화 필요)**: 결제키(`paymentKey`), 출금 계좌번호, 휴대폰 번호
- **BCrypt (단방향 해시)**: 비밀번호
- **미저장 원칙**: **판매자 정산 계좌번호는 토스페이먼츠에 전달만 하고 DB에 저장하지 않는다.**
- **키 관리**: 암호화 키·시크릿은 코드에 절대 하드코딩하지 않고 환경 변수로 주입한다.
- **로그 마스킹**: 결제키, 계좌번호, 휴대폰 번호, 토큰은 로그·`toString()`·예외 메시지에 평문으로 출력하지 않는다.

---

## 7. 금지 패턴 (안티패턴)

클로드가 아래 패턴을 생성하면 규칙 위반으로 간주하고 즉시 수정하세요.

- 도메인 간 FK 설정, 타 도메인 Entity 직접 참조(`@ManyToOne` 등), Cross-schema JOIN
- `Idempotency-Key` 누락된 주문서 생성 API 또는 멱등성 체크 없는 결제·환불·정산 핸들러
- 결제 금액(예치금·카드)을 주문 전체가 아닌 주문상품 단위로 쪼개 저장하거나, 환불 시 예치금을 카드보다 먼저 반환
- 카드 취소 실패/미완료 상태에서 예치금을 먼저 반환
- `groupbuy`에서 무산 시 같은 결제의 다른 공구/일반 상품까지 함께 취소
- DB 락 없이 공구 인원 증가 / 슬롯 선점 / 예치금 차감 수행
- `@TransactionalEventListener(phase = AFTER_COMMIT)` 없이 트랜잭션 도중 외부 알림/후속 도메인 상태 변경을 직접 실행
- 판매자 정산 계좌번호 DB 저장 또는 민감 정보 평문 저장/로그 출력
- 세미 범위를 벗어난 Kafka/Outbox, Redis 분산 락, ElasticSearch, Spring Batch 임의 도입

---

## 8. 클로드 작업 진행 프로토콜

1. 코드 생성 전 **변경 파일 목록, 모듈 의존 경계, DB 락 범위, 이벤트 발행/수신(커밋 후 처리) 시점**을 먼저 제안하고 승인받는다.
2. 전체를 한 번에 생성하지 않고 **담당 도메인 및 유스케이스 단위**로 구현하고, 매 단계마다 `./gradlew test`를 통과시키고 모듈 경계 규칙을 직접 확인한다(자동 검사는 추가 예정).
3. 특히 핵심 검증 테스트를 반드시 포함한다:
   - 슬롯 15분 선점: 다건 중 1건 실패 시 전체 롤백 + `409 UNAVAILABLE_ITEMS` 반환
   - 동시성: 공구 마지막 인원/마지막 슬롯 동시 요청, 예치금 동시 차감
   - 부분 무산: 혼합 주문(공구+공구+일반) 중 1개 공구 무산 시 해당 항목만 취소·환불
   - 환불 순서: 카드 우선 부분 취소 → 잔액 부족분만 예치금 반환 (카드 취소 성공 후 반환)
   - 시간 경계: 공구 마감 5분 전 이후 주문서 생성 차단, 마감 시각 이후 결제 차단