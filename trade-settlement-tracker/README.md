# Trade Settlement Tracker

A small REST API for tracking the settlement of booked trades. Each trade you book
automatically opens a `PENDING` settlement instruction, which can then be moved to
`SETTLED` or `FAILED`.

This repo is intentionally built on a **legacy stack** so that upgrading it to
**Java 17 + Spring Boot 3.2** is a realistic, repo-wide migration exercise. See
[Intentional legacy idioms](#intentional-legacy-idioms) below.

## Current versions

| Component            | Version            |
| -------------------- | ------------------ |
| Java                 | 11                 |
| Spring Boot          | 2.6.15             |
| Spring Framework     | 5.3.x (managed)    |
| Spring Security      | 5.6.x (managed)    |
| Hibernate ORM        | 5.6.x (managed)    |
| Jakarta/Java EE APIs | `javax.*`          |
| Build tool           | Maven              |
| Database             | H2 (in-memory)     |
| Test                 | JUnit 5, MockMvc, spring-security-test |
| CI                   | GitHub Actions, Temurin JDK 11 |

> Versions without an explicit number are pinned transitively by the
> `spring-boot-starter-parent:2.6.15` BOM.

## Build & run

```bash
# Build and run the test suite
mvn clean verify

# Run the application
mvn spring-boot:run
```

The app starts on `http://localhost:8080`. On startup (outside the `test` profile)
two sample trades are seeded.

The H2 web console is available at `http://localhost:8080/h2-console`
(JDBC URL `jdbc:h2:mem:settlementdb`, user `sa`, no password).

## Authentication

- `GET` endpoints are public.
- Mutating endpoints (`POST`) require HTTP Basic auth.
- In-memory user: **`trader`** / **`password`**.

```bash
curl -u trader:password -X POST http://localhost:8080/api/trades \
  -H 'Content-Type: application/json' \
  -d '{
        "counterparty": "ACME Securities",
        "instrument": "AAPL",
        "direction": "BUY",
        "quantity": 1000,
        "price": 187.45,
        "currency": "USD",
        "tradeDate": "2026-06-19T00:00:00.000+00:00",
        "settlementDate": "2026-06-23T00:00:00.000+00:00"
      }'
```

## API

| Method | Path                              | Auth   | Description                              |
| ------ | --------------------------------- | ------ | ---------------------------------------- |
| GET    | `/api/trades`                     | public | List all trades                          |
| GET    | `/api/trades/{id}`                | public | Get a single trade                       |
| POST   | `/api/trades`                     | basic  | Book a trade (opens a PENDING settlement)|
| GET    | `/api/settlements`                | public | List all settlements                     |
| GET    | `/api/settlements/{id}`           | public | Get a single settlement                  |
| GET    | `/api/settlements/status/{status}`| public | Filter by status (`PENDING`/`SETTLED`/…) |
| POST   | `/api/settlements/{id}/settle`    | basic  | Mark a PENDING settlement as SETTLED     |
| POST   | `/api/settlements/{id}/fail?reason=…` | basic | Mark a settlement as FAILED          |

## Project layout

```
src/main/java/com/example/settlement
├── TradeSettlementTrackerApplication.java
├── DataInitializer.java          # seeds sample data (skipped under "test" profile)
├── config/SecurityConfig.java    # WebSecurityConfigurerAdapter (deprecated)
├── controller/                   # TradeController, SettlementController
├── dto/TradeRequest.java         # javax.validation constraints
├── entity/                       # Trade, Settlement (+ Direction, SettlementStatus enums)
├── exception/                    # ResourceNotFoundException, GlobalExceptionHandler
├── repository/                   # Spring Data JPA repositories
└── service/                      # TradeService, SettlementService
```

## Intentional legacy idioms

These are deliberate. They are the things a Java 17 / Spring Boot 3.2 migration must
touch — all mechanical, but they reach across the whole codebase:

| Legacy idiom (here)                              | Migration target                                           | Files affected |
| ------------------------------------------------ | ---------------------------------------------------------- | -------------- |
| `javax.persistence.*` imports                    | `jakarta.persistence.*`                                    | entities       |
| `javax.validation.*` imports                     | `jakarta.validation.*`                                     | DTO, controller |
| `WebSecurityConfigurerAdapter` subclass          | a `SecurityFilterChain` `@Bean`                            | `SecurityConfig` |
| `configure(AuthenticationManagerBuilder)`        | an `InMemoryUserDetailsManager` `@Bean`                    | `SecurityConfig` |
| `antMatchers(...)` + `.and()` builder chaining   | `requestMatchers(...)` + lambda DSL                        | `SecurityConfig` |
| `java.util.Date` / `@Temporal` / `Calendar`      | `java.time.*` (e.g. `LocalDate` / `Instant`)              | entities, DTO, services, seeder, handler |
| `spring-boot-starter-parent:2.6.15`              | `3.2.x`                                                    | `pom.xml`      |
| `<java.version>11</java.version>`                | `17`                                                       | `pom.xml`      |
| `setup-java` `java-version: '11'`                | `'17'`                                                     | CI workflow    |

The `javax` → `jakarta` rename alone touches every entity, the DTO, and a controller,
so the diff spans most of the source tree — but each change is straightforward and the
upgrade is designed to fully succeed.
