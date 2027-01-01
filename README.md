# 스드메 공동구매 서비스

스튜디오, 드레스, 메이크업 공동구매 서비스의 백엔드입니다.

## 기술 스택

- Java 25
- Spring Boot 4.2.1 (Web MVC, Data JPA, Validation, Actuator)
- PostgreSQL 18
- Gradle

## 로컬에서 실행하기

JDK 25와 Docker만 있으면 됩니다. 앱을 실행하면 `compose.yaml`의 PostgreSQL 18 컨테이너가 자동으로 함께 실행됩니다.

```bash
./gradlew bootRun
```

IDE에서는 `WeddingApplication`을 실행하면 됩니다. 실행 상태는 http://localhost:8080/actuator/health 에서 확인합니다.

앱을 종료해도 DB 컨테이너는 계속 실행됩니다.

```bash
docker compose stop      # DB 중지 (데이터 유지)
docker compose down -v   # DB 삭제 (데이터도 삭제)
```

DB 포트나 앱 포트가 겹치면 `.env.example`을 `.env`로 복사해 값을 바꾸세요. `APP_PORT`는 앱을 컨테이너로 실행할 때만 적용됩니다.

### 앱까지 컨테이너로 실행하기

JDK 없이 배포용 이미지로 실행해 볼 때 사용합니다.

```bash
docker compose --profile app up --build
```

### 로그인 확인용 환경 변수

회원가입 API가 생기기 전까지는 로컬 테스트 계정으로 로그인을 확인합니다. 둘 다 넣지 않아도 앱은 실행됩니다.

| 환경 변수 | 용도 | 없으면 |
| --- | --- | --- |
| `LOCAL_TEST_ACCOUNT_PASSWORD` | `member@local.test`, `seller@local.test`, `admin@local.test` 계정의 비밀번호 | 계정을 만들지 않음 |
| `JWT_SECRET` | Access Token 서명 키 | 켤 때마다 임시 키를 만듦. 다시 켜면 이전 Access Token을 쓸 수 없음 |

실행 방법마다 넣는 곳이 다릅니다. `.env`는 Docker Compose만 읽고, `bootRun`이나 IntelliJ로 켠 앱은 읽지 않습니다.

| 실행 방법 | 넣는 곳 |
| --- | --- |
| `./gradlew bootRun` | 같은 터미널에서 먼저 환경 변수로 지정 |
| IntelliJ | Run > Edit Configurations > `WeddingApplication` > Environment variables |
| `docker compose --profile app up --build` | `.env.example`을 복사한 `.env` |

```bash
# macOS, Linux, Git Bash
export LOCAL_TEST_ACCOUNT_PASSWORD='원하는 비밀번호'
./gradlew bootRun
```

```powershell
# Windows PowerShell
$env:LOCAL_TEST_ACCOUNT_PASSWORD = '원하는 비밀번호'
.\gradlew.bat bootRun
```

- 서명 키는 `openssl rand -base64 32`로 만듭니다. Windows에서는 Git Bash에서 실행하세요.
- 이미 만든 테스트 계정은 비밀번호를 바꿔도 그대로입니다. 바꾸려면 DB에서 그 계정을 지우고 앱을 다시 실행하세요.
- `DB_PORT` 같은 DB 값은 `bootRun`으로 실행해도 `.env`가 적용됩니다. 앱이 함께 실행하는 Docker Compose가 읽기 때문입니다.
- 비밀번호와 키는 커밋하지 마세요.

## 패키지 구조

`com.hgd.wedding` 아래를 도메인별로 나눕니다. 엔티티는 각 도메인의 `domain` 패키지에 있습니다.

| 패키지 | 도메인 | DB 스키마 |
| --- | --- | --- |
| `member` | 회원, 판매자 등록 | `member` |
| `product` | 상품, 리뷰 | `product` |
| `reservation` | 슬롯, 15분 선점, 예약, 일정 변경 | `reservation` |
| `cart` | 장바구니 | `cart` |
| `groupbuy` | 공구, 참여 인원, 마감 판정 | `groupbuy` |
| `order` | 주문서, 하위 주문 | `orders` |
| `notification` | 알림 | `notification` |
| `payment` | 결제, 예치금 | `payment` |
| `settlement` | 정산 | `settlement` |
| `common` | 공통 엔티티와 설정 | 없음 |

- DB는 하나이고 도메인마다 스키마를 나눕니다. 엔티티의 `@Table`에 `schema`를 꼭 적어 주세요. `order`는 SQL 예약어라 스키마 이름만 `orders`입니다.
- 다른 도메인은 엔티티 연관관계 없이 ID(`Long`)로만 참조합니다.
- 생성 시각과 수정 시각은 `BaseEntity`를 상속하면 자동으로 채워집니다.
- 엔티티를 고치면 로컬 DB에 컬럼이 자동으로 추가됩니다. enum 값을 추가하거나 컬럼의 타입, 이름, 필수 여부를 바꿨다면 `docker compose down -v`로 로컬 DB를 지우고 다시 실행하세요.
- 스키마는 로컬과 테스트에서 자동으로 만들어집니다. 배포 환경에서는 앱을 실행하기 전에 스키마와 테이블이 있어야 합니다.

## 프로필

| 프로필 | 용도 | 테이블 관리 |
| --- | --- | --- |
| `local` (기본값) | 로컬 개발 | 엔티티에 맞춰 자동 변경 (`ddl-auto: update`) |
| `prod` (Docker 이미지 기본값) | 배포 | 검증만 함 (`ddl-auto: validate`) |

## 배포용 이미지

```bash
docker build -t wedding .
```

컨테이너에는 `DB_HOST`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` 환경 변수가 필요합니다. `DB_PORT`는 기본값이 5432입니다. `JWT_SECRET`이 없으면 앱이 실행되지 않습니다. 프론트 화면 주소는 `CORS_ALLOWED_ORIGINS`에 쉼표로 나눠 적습니다. 비어 있으면 다른 주소의 화면에서 API를 부를 수 없습니다. 로드 밸런서의 헬스 체크 경로는 `/actuator/health/readiness`입니다.

## 테스트

테스트는 Testcontainers로 PostgreSQL 18을 띄우므로 Docker가 실행 중이어야 합니다.

```bash
./gradlew test
```
