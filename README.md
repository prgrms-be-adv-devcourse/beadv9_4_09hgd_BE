# 스드메 공동구매 서비스

스튜디오, 드레스, 메이크업 공동구매 서비스의 백엔드입니다.

## 기술 스택

- Java 25
- Spring Boot 4.2.1 (Web MVC, Data JPA, Validation, Actuator)
- PostgreSQL 18
- Gradle

## 테스트

테스트는 Testcontainers로 PostgreSQL 18을 띄우므로 Docker가 실행 중이어야 합니다.

```bash
./gradlew test
```
