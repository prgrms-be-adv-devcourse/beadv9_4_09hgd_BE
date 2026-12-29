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

IDE에서는 `GroupbuyApplication`을 실행하면 됩니다. 실행 상태는 http://localhost:8080/actuator/health 에서 확인합니다.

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

## 프로필

| 프로필 | 용도 | 테이블 관리 |
| --- | --- | --- |
| `local` (기본값) | 로컬 개발 | 엔티티에 맞춰 자동 변경 (`ddl-auto: update`) |
| `prod` (Docker 이미지 기본값) | 배포 | 검증만 함 (`ddl-auto: validate`) |

## 배포용 이미지

```bash
docker build -t groupbuy .
```

컨테이너에는 `DB_HOST`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD` 환경 변수가 필요합니다. `DB_PORT`는 기본값이 5432입니다. 로드 밸런서의 헬스 체크 경로는 `/actuator/health/readiness`입니다.

## 테스트

테스트는 Testcontainers로 PostgreSQL 18을 띄우므로 Docker가 실행 중이어야 합니다.

```bash
./gradlew test
```
