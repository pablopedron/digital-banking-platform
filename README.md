# Digital Banking Platform

An educational backend for a fictional digital bank. The goal is to learn how banking software handles customers, accounts, transfers and financial records safely.

> **Project status:** Planning stage. This repository does not yet contain a running banking application. All clients, accounts and transactions in the future demo will be fictional. It is not a real bank or production-ready software.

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
| Spring Boot | REST API and application services |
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
- [ ] Initialize the Spring Boot project and PostgreSQL development environment.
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

The initial milestone is documentation only. Build and startup commands will be added when the application is initialized. Do not enter real bank information or credentials into the demo.

## Related project

The [Payment Gateway](https://github.com/pablopedron/payment-gateway) project will explore simulated payment processing in Go. Both applications are independent educational projects. A future adapter may connect their demo APIs; there is no working integration yet.
