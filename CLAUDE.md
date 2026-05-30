# CLAUDE.md

Jackpot service (take-home): publish bets to Kafka, contribute each bet to a matching jackpot pool,
and evaluate bets for a jackpot reward. **DDD + Hexagonal**, single Spring Boot service.

## Stack
Java 21 · Spring Boot 4.0.6 · Gradle 9.5.1 (wrapper) · Kafka (spring-kafka) · H2 (in-memory) · springdoc-openapi.

## Modules
- `common` — pure-Java domain base (UseCase/Handler/Port, exceptions). No Spring.
- `infra-common` — shared Spring REST infra (`BaseController`, `Response`, `RestExceptionHandler`).
- `jackpot-api/domain` — business logic, no Spring. Two contexts: `bet` (publish) and `jackpot` (contribution + reward).
- `jackpot-api/infra` — Spring adapters (REST, Kafka, JPA) + the `@SpringBootApplication`.

**Dependency rule:** `infra → domain → common`; domain never depends on Spring.

## Pattern
Controllers extend `BaseController` and call `publish(ReturnType.class, useCase)`. Each use case has a
`@DomainComponent` handler that `register(...)`s itself in `UseCaseHandlerRegistry`. Outbound work goes
through ports implemented by infra adapters. Strategy pattern for fixed/variable contribution & reward configs.

## Commands
```bash
./gradlew clean build                 # build + all tests
./gradlew :jackpot-api:domain:test    # one module
docker compose up -d                  # local Kafka (+ UI on :8090); needed to run the app
./gradlew :jackpot-api:bootRun        # http://localhost:8080  (Swagger UI: /swagger-ui.html)
```
