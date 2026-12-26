# Digital Banking Platform

An educational backend for a fictional digital bank. The goal is to learn how banking software handles customers, accounts, transfers and financial records safely.

> **Project status:** Initial application and local PostgreSQL configuration added. The health endpoint is implemented by Spring Boot Actuator; banking features are still planned. Build and database startup have not yet been verified in the development environment. This is a fictional demo, not a real bank or production-ready software.

## Goals

- Provide a REST API for customers, bank accounts and internal transfers.
- Store money exactly and prevent invalid amounts or overdrafts.
- Make transfers atomic: either all changes succeed or none are saved.
- Prevent duplicate transfers when a client retries a request.
- Keep an append-only double-entry ledger and a clear audit trail.
- Protect data with authentication, roles and account ownership checks.
- Detect suspicious patterns using simple educational rules and synthetic data.

## Planned technology

| Technology | Purpose |
| --- | --- |
| Java 21 | Backend language |
| Spring Boot 4.0.10 | REST API and application services |
| Maven | Build and dependency management |
| PostgreSQL | Persistent financial data |
| Flyway | Database migrations |
| Docker Compose | Local development environment |
| JUnit | Unit and integration tests |
| GitHub Actions | Continuous integration |

## Architecture

Start with a modular monolith. This keeps local development simple while separating banking responsibilities.

```mermaid
flowchart TD
    Client[Demo client] --> API[REST API]
    API --> Security[Authentication and access control]
    Security --> Customer[Customer module]
    Security --> Account[Account module]
    Security --> Transfer[Transfer module]
    Transfer --> Ledger[Ledger module]
    Transfer --> Risk[Risk rules]
    Transfer --> Audit[Audit module]
    Customer --> DB[(PostgreSQL)]
    Account --> DB
    Ledger --> DB
    Audit --> DB
```

The modules will use services and repository interfaces. Financial checks belong in the domain and service layers, not just in the HTTP controllers.

## Planned API

These endpoints describe the target design; they are not implemented yet.

| Method | Path | Purpose |
| --- | --- | --- |
| POST | /api/customers | Register a demo customer |
| POST | /api/auth/token | Authenticate a demo user |
| POST | /api/accounts | Open a fictional bank account |
| GET | /api/accounts/{id} | Read an account |
| POST | /api/transfers | Create an internal transfer |
| GET | /api/accounts/{id}/transactions | Read transaction history |

## Transfer rules

A transfer will validate the amount and currency, check both accounts, confirm the caller has access to the source account, and verify available funds. A client will provide an idempotency key so that repeating the same request cannot charge the account twice.

The debit and credit entries must balance and be saved in the same database transaction. Concurrent requests must not spend the same balance. Failed operations must not leave partial ledger entries.

Amounts will use fixed-precision decimal arithmetic; floating-point values will not be used for money. The first demo will focus on internal transfers in EUR.

## Development roadmap

- [x] Define project scope and architecture.
- [x] Add the Spring Boot project and PostgreSQL development configuration (runtime verification pending).
- [ ] Add domain models, money validation and database migrations.
- [ ] Add customer registration and validation.
- [ ] Add authentication and role-based access.
- [ ] Implement account management.
- [ ] Implement atomic and idempotent transfers.
- [ ] Add double-entry accounting and integrity tests.
- [ ] Add transaction history and pagination.
- [ ] Add educational suspicious-transaction rules.
- [ ] Add safe audit events.
- [ ] Add integration and concurrency tests.
- [ ] Configure continuous integration.
- [ ] Write API examples and local setup documentation.

## Local development

Requirements: JDK 21, Maven 3.9+, Docker with the Compose plugin, and a local shell. Do not enter real bank information or credentials into the demo.

Create a local environment file (only once):

```sh
umask 077
cp .env.example .env
```

Edit `.env` and set `POSTGRES_PASSWORD` to a new local-only password (for example, generate one with `openssl rand -hex 24`). Keep the file private and never commit it. The sample file intentionally has no password. From the project root, in a POSIX shell:

```sh
docker compose up -d --wait
set -a
. ./.env
set +a
mvn spring-boot:run
```

In another terminal:

```sh
curl -i http://127.0.0.1:8080/actuator/health
```

Expected with a healthy database: HTTP 200 and `{"status":"UP"}`. If PostgreSQL becomes unavailable, the health endpoint should report DOWN. Only the health management endpoint is exposed; details are hidden. The web server and database port bind to loopback by default.

Run the initial HTTP smoke tests without PostgreSQL:

```sh
mvn test
```

The smoke tests disable database auto-configuration; they check application startup, health and management endpoint exposure, not PostgreSQL connectivity. The Compose environment uses a local bootstrap database role, not a production privilege model. Database tables and Flyway migrations will follow in the next milestone.

Stop the Java process with Ctrl+C, then stop PostgreSQL with `docker compose down`. The named volume preserves data. Changing the password in the environment does not change a role password in an existing PostgreSQL volume.

Source layout: `src/main/java` holds the application entry point and future banking modules, `src/main/resources` holds runtime configuration, and `src/test/java` holds tests.

## Related project

The [Payment Gateway](https://github.com/pablopedron/payment-gateway) project will explore simulated payment processing in Go. Both applications are independent educational projects. A future adapter may connect their demo APIs; there is no working integration yet.
