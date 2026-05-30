# Jackpot Backend

Backend service for jackpot contribution and reward processing.

**Stack:** Java 21, Spring Boot 4.0.6, Gradle 9.5.1 (wrapper included).

## Architecture

DDD + Hexagonal (ports & adapters), single service: driving adapters (REST + Kafka consumer) →
application core → driven adapters (Kafka publisher + JPA), with `jackpot-bets` produced and consumed
in-process.

| End-to-end flow | Use-case dispatch |
| --- | --- |
| ![End-to-end flow](diagrams/architecture.svg) | ![Handler dispatch](diagrams/handler-dispatch.svg) |

## Build

```bash
# Build everything (all modules, with tests)
./gradlew clean build

# Build without running tests
./gradlew clean build -x test
```

## Kafka (local)

The service publishes bets to and consumes them from the `jackpot-bets` topic, so a broker must be
running. A single-node Kafka (KRaft, no ZooKeeper) is provided via Docker Compose:

```bash
# Start Kafka before running the app
docker compose up -d

# Stop it (add -v to also drop the data)
docker compose down
```

The app connects to `localhost:9092` by default — override with the `KAFKA_BOOTSTRAP_SERVERS`
environment variable. Topics (`jackpot-bets` and its dead-letter topic `jackpot-bets.DLT`) are
auto-created on first use. Note that bet publishing is **synchronous** (a publish failure is returned
to the caller), so Kafka must be up for `POST /api/v1/bet` to succeed.

A web UI for browsing topics, partitions, and messages (including the dead-letter topic) is included
and available at **http://localhost:8090** once the stack is up.

## Run

```bash
# Run the jackpot-api service (http://localhost:8080) — start Kafka first (see above)
./gradlew :jackpot-api:bootRun
```

**API docs:** once running, the Swagger UI is at **http://localhost:8080/swagger-ui.html** and the
raw OpenAPI spec at **http://localhost:8080/v3/api-docs** (springdoc-openapi).

## Endpoints

| Method & path | Purpose |
| --- | --- |
| `POST /api/v1/bet` | Publish a bet to the `jackpot-bets` topic |
| `POST /api/v1/jackpot` | Create a jackpot (fixed/variable contribution + reward config) |
| `GET /api/v1/jackpot/{id}` | Get a jackpot |
| `GET /api/v1/jackpot/{id}/contributions` | List a jackpot's contributions (paginated) |
| `GET /api/v1/jackpot/{id}/rewards` | List a jackpot's rewards (paginated) |
| `POST /api/v1/reward/evaluate` | Evaluate a bet for the jackpot reward |
| `GET /actuator/health` | Health — includes a custom `kafka` broker component |

### Try it

Ready-to-run request files (IntelliJ HTTP Client) live in [`http/`](http/) — open one and run the
requests top to bottom (start Kafka and the app first):

- [`http/flow-fixed-fixed.http`](http/flow-fixed-fixed.http) — fixed contribution + fixed reward: 8 bets
  grow the pool, then the reward is awarded and the pool resets.
- [`http/flow-variable-variable.http`](http/flow-variable-variable.http) — variable contribution + variable
  reward: bets push the pool past its limit, forcing a guaranteed reward.

Bets are consumed asynchronously, so after firing the bets use the `GET /jackpot/{id}` request to confirm
the pool grew before evaluating. (Or use the Swagger UI at `/swagger-ui.html`.)

## Test

```bash
# All tests
./gradlew test

# Tests for a single module
./gradlew :jackpot-api:domain:test
```

## Implementation notes and considerations

- **Reward-path concurrency.** Reward evaluation is a synchronous endpoint that can race with itself
  and with the consumer over the same jackpot. It is guarded by an optimistic lock (`@Version` on the
  jackpot) and a `@Transactional` boundary so the operation "decide → award → reset" is atomic and a stale write fails
  rather than double-paying. Contributions are serialized per jackpot by the Kafka partition key
  (`jackpotId`).

- **Idempotency.** To prevent a bet being counted twice there is a unique constraint on `betId` in `jackpot_contributions` plus an
  `existsByBetId` pre-check in `AddContributionHandler` — `betId` is the natural idempotency key (one contribution per bet). The pre-check handles the normal redelivery case cleanly.

- **Consumer error handling.** A `DefaultErrorHandler` (see `KafkaConsumerErrorConfig`) retries a
  failing `jackpot-bets` record with a bounded backoff (3 attempts, 1s apart — riding out transient
  errors such as an optimistic-lock clash) and then hands it to a `DeadLetterPublishingRecoverer`,
  which republishes it to a `jackpot-bets.DLT` topic instead of logging-and-dropping it, so it can be
  inspected or replayed. The consumer deserializers are wrapped in `ErrorHandlingDeserializer`, so a
  malformed payload becomes a `DeserializationException` that is marked non-retryable
  and routed straight to the DLT rather than blocking the partition.

