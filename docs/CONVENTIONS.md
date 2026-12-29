# CONVENTIONS.md — 코드 컨벤션, 커밋·PR 규칙

공구하객단 BE에서 코드를 쓰고 커밋과 PR을 올릴 때 따르는 규칙입니다. 무엇을 만들지와 도메인 경계는 [ARCHITECTURE.md](ARCHITECTURE.md)를, 실행 방법은 [README](../README.md)를 보세요.

**(제안)** 표시가 있는 항목은 아직 팀에서 정하지 않은 초안입니다. 나머지는 지금 코드, 도메인별 API 명세, [ERD 공유 규칙](https://claude.ai/artifact/MDMkuyUhHt237iGr6oWsZp), 팀 커밋 컨벤션에 있거나 Spring·JPA 동작 때문에 필요한 규칙입니다.

---

## 1. 패키지 구조

루트 패키지는 `com.hgd.wedding`이고, 그 아래를 도메인별로 나눕니다.

```
com.hgd.wedding
├── member  product  reservation  cart  groupbuy
├── order  payment  settlement  notification
└── common        # 공통 엔티티와 설정. 특정 도메인의 로직은 넣지 않는다
```

도메인 패키지 안은 역할로 나눕니다. 지금 있는 것은 `domain`뿐이고, 나머지는 **(제안)**입니다.

| 패키지 | 넣는 것 | 다른 도메인에서 사용 |
| --- | --- | --- |
| `domain` | 엔티티, 상태 enum | 금지 |
| `api` | `~Port`·`~Facade` 인터페이스와 그 입출력 타입, 이벤트 | 가능 |
| `application` | 서비스, 이벤트 리스너, 스케줄러 | 금지 |
| `infrastructure` | 리포지토리, 외부 API 연동 | 금지 |
| `presentation` | 컨트롤러, 요청·응답 DTO | 금지 |

## 2. 이름

- 용어는 ERD 공유 규칙의 용어표를 따릅니다. 같은 대상을 다른 이름으로 부르지 않습니다.

| 대상 | 사용 | 사용하지 않음 |
| --- | --- | --- |
| 회원 | `member` | `user` |
| 판매자(업체) | `seller`, `sellerId`(값은 `member.id`) | `vendor`, `company`, `shop` |
| 공구 | `groupbuy`, `Groupbuy` | `group_buy`, `GroupBuy` |
| 선점 | `slot_hold` | `lock` |
| 홀딩 | `payment_hold` | `hold` |
| 예약 | `reservation` | `booking` |
| 예치금 | `wallet` | `deposit` |
| 주문서 | `orders`, `Order` | `checkout` |
| 주문서 안의 상품 | `order_item` | `checkout_item` |
| 하위 주문(상품마다 하나) | `sub_order` | `participation_order` |

- 주문서 API 경로는 `/api/v1/orders`, 하위 주문은 `/api/v1/sub-orders`입니다. 기획서의 `checkout`, `checkoutId`는 `order`, `orderId`로 읽습니다.
- enum 이름은 엔티티 이름으로 시작합니다. 상태는 `{엔티티}Status`이고, 그 밖에는 `OrderItemType`처럼 짓습니다. 값은 `UPPER_SNAKE`로 쓰고 취소는 `CANCELED`(L 하나)입니다.
- JSON 필드는 컬럼 이름의 camelCase입니다. 예: `order_item_id` → `orderItemId`
- 줄임말을 쓰지 않습니다. 예: `rcrtEndAt` 대신 `recruitEndAt`

## 3. 코드 스타일

- 들여쓰기는 탭입니다.
- import는 `com.hgd` → `jakarta` → `java` → `lombok` → `org` 순서로 묶고 사이에 빈 줄을 둡니다. static import는 맨 위에 둡니다. 와일드카드(`*`)는 쓰지 않습니다.
- 주석은 한국어로, 코드만 봐서는 알 수 없는 이유나 조건을 적습니다. 엔티티와 상태값에는 `/** */` 한 줄 설명을 답니다.
- 의존성은 생성자로 주입합니다(`@RequiredArgsConstructor`). **(제안)**
- DTO, 이벤트, `Port`의 입출력 타입은 `record`로 만들고 엔티티를 그대로 반환하지 않습니다. **(제안)**

## 4. 엔티티와 DB

```java
/** 주문서. */
@Entity
@Table(
	name = "orders",
	schema = "orders",
	indexes = @Index(name = "idx_orders_member_id_status", columnList = "member_id, status")
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Order extends BaseEntity {
```

- `@Table`에 도메인의 `schema`를 적습니다. 스키마 이름은 도메인 패키지 이름과 같고, `order`만 SQL 예약어라 `orders`입니다. 네이티브 SQL에서는 `payment.payment_hold`처럼 스키마까지 적습니다.
- 롬복 애너테이션은 위 네 개를 씁니다. `@Setter`와 `@Data`는 쓰지 않고, 상태는 `cancel()`처럼 뜻이 드러나는 메서드로 바꿉니다.
- 모든 엔티티는 `BaseEntity`를 상속해 `created_at`, `updated_at`을 채웁니다. 추가만 하는 이력, 원장, 이벤트 기록도 같습니다.
- 연관관계는 같은 도메인 안에서만 걸고 `fetch = FetchType.LAZY`를 적습니다. 다른 도메인은 `Long` ID로만 참조합니다.
- 필수 컬럼에는 `nullable = false`를, 문자열에는 `length`를 적습니다.
- 기본값은 `@Builder.Default`와 `@ColumnDefault`에 함께 적습니다. `@Builder.Default`가 없으면 빌더가 필드의 초깃값을 무시합니다.

| 종류 | 컬럼 | Java |
| --- | --- | --- |
| PK | `id BIGINT` (IDENTITY) | `Long` |
| 금액(원) | `_amount BIGINT` (행에 금액이 하나면 `amount`) | `long` |
| 비율(%) | `_rate NUMERIC(5,2)` | `BigDecimal` |
| 시각(한국 시간) | `_at TIMESTAMP(6)` | `LocalDateTime` |
| 상태 | `status VARCHAR(30)` | enum, `@Enumerated(EnumType.STRING)` |
| 불리언 | `is_` BOOLEAN | `boolean` |
| 다른 도메인에서 복사해 둔 당시 값 | `_snapshot` (ID 컬럼은 `{대상}_id` 그대로) | 원본과 같은 타입 |

- 인덱스는 `idx_{테이블}_{컬럼}`, 유니크 제약은 `uk_{테이블}_{컬럼}`입니다. 컬럼 이름은 줄이지 않고 모두 적습니다.
- 이벤트 처리 기록 테이블은 `{도메인}_processed_event`이고 `(event_id, event_type)`에 유니크 제약을 둡니다.
- 테이블 구조는 담당자만 바꿉니다. 다른 도메인이 참조하는 테이블이나 컬럼의 이름·타입을 바꾸거나 삭제할 때는 팀 채널에 먼저 알립니다.

## 5. 트랜잭션, 이벤트, API

도메인 간 호출, 락, 멱등성, 응답 형식은 `ARCHITECTURE.md` 2~5장을 따릅니다. 코드로 옮길 때는 아래를 지킵니다.

- `@Transactional`은 서비스에 붙이고, 조회는 `readOnly = true`로 둡니다. **(제안)**
- 행 여러 개를 잠글 때는 ID 오름차순으로 잠가 데드락을 막습니다.
- `AFTER_COMMIT` 리스너에서 DB를 바꾸려면 새 트랜잭션이 필요합니다. `@Transactional(propagation = REQUIRES_NEW)`를 함께 붙입니다.
- 외부 API(토스페이먼츠)는 DB 락을 잡은 채로 호출하지 않습니다. **(제안)**
- 에러 코드는 `UPPER_SNAKE`로 짓고 대상을 앞에 둡니다. 예: `PRODUCT_NOT_FOUND`, `SLOT_UNAVAILABLE`. 공통 코드 `INVALID_INPUT`, `UNAUTHORIZED`, `FORBIDDEN`에는 도메인 접두사를 붙이지 않습니다.
- API 명세의 응답 예시는 `data` 안의 값만 적어도 됩니다. 명세 맨 위에 그렇다고 한 줄 적습니다.

## 6. 테스트

- 클래스 이름은 `{대상}Tests`, 메서드 이름은 한국어 문장으로 씁니다. 예: `취소된_예약의_슬롯은_다시_예약할_수_있다`
- DB를 쓰는 테스트는 `TestcontainersConfiguration`을 `@Import`해 PostgreSQL 18에서 돌립니다. H2는 쓰지 않습니다.
- 동시성 테스트에는 `@Transactional`을 붙이지 않습니다. 다른 스레드가 커밋되지 않은 데이터를 볼 수 없기 때문입니다.
- 현재 시각에 따라 결과가 바뀌는 코드는 `Clock`을 주입받아 마감 경계를 고정된 시각으로 테스트합니다. **(제안)**

## 7. 브랜치와 커밋

- `main`에 직접 푸시하지 않고 브랜치에서 PR을 올립니다. GitHub에서 막혀 있지 않으므로 각자 지켜야 합니다. **(제안)**
- 브랜치 이름은 `feature/{내용}`입니다. 예: `feature/domain-entities`. 기능이 아니면 `fix/`, `docs/`, `refactor/`, `chore/`를 씁니다. **(제안)**
- 커밋 제목은 `{유형}: {한국어 제목}`이고, 50자 이내로 쓰며 마침표를 붙이지 않습니다.
- 제목과 본문 사이에 빈 줄을 둡니다. 본문에는 무엇을 왜 바꿨는지 적고, 여러 개면 `-`로 나눕니다.

| 유형 | 의미 |
| --- | --- |
| `Feat` | 기능 추가 |
| `Fix` | 버그 수정 |
| `Docs` | 문서 수정 |
| `Style` | 동작이 바뀌지 않는 코드 형식 수정 |
| `Refactor` | 리팩터링 |
| `Test` | 테스트 추가·수정 |
| `Chore` | 빌드, 의존성, 설정 등 기타 |
| `Comment` | 주석 추가·수정 |
| `Rename` / `Remove` | 파일 이동·이름 변경만 / 파일 삭제만 |
| `!BREAKING CHANGE` / `!HOTFIX` | 큰 API 변경 / 급한 치명적 버그 수정 |

```
Fix: 선점 전에도 주문서 항목을 저장할 수 있게 변경

- order_item.slot_hold_id의 필수 조건 제거
- 주문서 항목을 먼저 저장하는 순서를 테스트로 추가
```

## 8. PR

- PR 하나에는 유스케이스 하나를 담습니다. 제목은 커밋 제목과 같은 형식입니다.
- 본문에는 아래 내용을 적습니다. 해당 없는 항목은 뺍니다.
  - **요약**: 무엇을 왜 바꾸는지
  - **변경 내용**: 도메인별 변경, 락 범위, 이벤트 발행·수신
  - **확인한 내용**: 실행한 명령과 결과, 직접 확인한 동작
  - **정해야 할 것**: 리뷰어나 팀의 결정이 필요한 내용
- 올리기 전에 `./gradlew check`를 통과시킵니다. 지금은 테스트만 실행하고 모듈 경계 검사와 GitHub Actions는 추가할 예정이므로, 다른 도메인의 엔티티나 리포지토리를 import하지 않았는지 직접 확인합니다.
- 다른 도메인의 코드를 고치거나 다른 도메인이 참조하는 테이블·컬럼, 이벤트, `Port`를 바꾸면 그 담당자를 리뷰어로 지정합니다.
- 팀원 1명 이상의 승인을 받고, 작성자가 머지 커밋(Create a merge commit)으로 머지합니다. **(제안)**
- `.env`, 키, 비밀번호는 커밋하지 않습니다. 새 환경 변수는 `.env.example`과 README에 추가합니다.
