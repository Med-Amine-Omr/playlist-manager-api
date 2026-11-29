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

## Roadmap
- [x] v0.1.0 — Project foundation
- [ ] v0.2.0 — Song catalog
- [ ] v0.3.0 — Playlist CRUD