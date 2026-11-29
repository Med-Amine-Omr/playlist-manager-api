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

## Song catalog

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/v1/songs?q=&genre=&page=&size=` | Search. `q` matches title, artist or album (case-insensitive). Sorted by artist, then title. |
| GET | `/api/v1/songs/{id}` | Song details |
| GET | `/api/v1/genres` | Available genres |

Errors follow RFC 9457 (`application/problem+json`).

**Demo data** — 60 songs loaded by Flyway (`V2__seed_demo_songs.sql`): 10 genres × 2 artists × 3 songs.
This shape makes the SMART and GENRE_BALANCED shuffles demonstrable. Durations and BPMs are approximate.

**Known limitations**
- Accent-insensitive search (`beyonce` → `Beyoncé`) would require the PostgreSQL `unaccent` extension.
- `LIKE '%text%'` does not use indexes; `pg_trgm` would be the next step for a large catalog.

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