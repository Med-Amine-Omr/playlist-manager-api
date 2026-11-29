# Playlist Manager API

Backend of the Music Playlist Management System — Spring Boot, hexagonal architecture, DDD.

## Tech stack
- Java 21, Spring Boot 4.2.0
- PostgreSQL, Flyway
- springdoc-openapi (Swagger UI)
- JUnit 5, Testcontainers, ArchUnit

## Architecture
Hexagonal (ports & adapters):

| Package | Responsibility | May depend on |
|---|---|---|
| `domain` | Business model and rules, pure Java | nothing |
| `application` | Use cases, inbound/outbound ports | `domain` |
| `adapter.in` | REST controllers, DTOs | `application`, `domain` |
| `adapter.out` | Persistence, exporters | `application`, `domain` |
| `config` | Spring wiring | everything |

These rules are enforced by ArchUnit tests (`HexagonalArchitectureTest`).

## Run locally
Requirements: JDK 21, Docker.

    ./mvnw spring-boot:run

PostgreSQL is started automatically through Docker Compose.

- Swagger UI: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/actuator/health

## Tests

    ./mvnw verify

## Branching strategy
Simplified GitFlow:

| Branch | Purpose |
|---|---|
| `main` | Production. Protected, receives only release PRs. Every merge is tagged `vX.Y.Z`. |
| `develop` | Integration, default branch. Protected, receives only feature PRs. |
| `feature/*` | One branch per milestone or feature, merged into `develop` through a PR. |
| `release/*` | Version bump before going to production, merged into `main` through a PR. |

Both protected branches require a pull request and a green CI.

## Roadmap
- [x] v0.1.0 — Project foundation
- [ ] v0.2.0 — Song catalog
- [ ] v0.3.0 — Playlist CRUD