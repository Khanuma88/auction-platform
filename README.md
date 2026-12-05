# Online Auction Platform (P34)

Sellers list items, buyers bid, and the highest bid at closing time wins.

Course project — *Rapid Development of Java Applications Using Programming Frameworks*, 2026/27.

## Current state: Milestone M2

| M2 item | Status | Where |
|---|---|---|
| Persistence layer: JPA entities for the whole domain | Done | `src/main/java/com/auction/domain` |
| Spring Data repositories | Done | `src/main/java/com/auction/repository` |
| Migrations | Done | `V1__create_domain_schema.sql`, `V2__seed_categories.sql` |
| Seed data (users, auctions, lots, bids, proxy bid, moderation case) | Done | `V3__seed_demo_data.sql` |
| Hibernate checks entities against the Flyway schema | Done | `ddl-auto: validate` in `application.yml` |
| Parent–child CRUD on the screens (Auction → Lot) | Done | <http://localhost:8080/auctions> |

Screens: auction list (with empty state), auction detail with its lots, auction create/edit form,
lot create/edit form, delete for both with confirmation. Forms use form objects (`AuctionForm`,
`LotForm`), Bean Validation with messages from `messages.properties`, POST-redirect-GET and
flash messages.

Until Spring Security is added (M3), new auctions are assigned to the demo seller `seller1`.

### Demo users

All demo users have the password `password` (login comes in M3).

| Username | Role |
|---|---|
| admin | ADMIN |
| moderator | MODERATOR |
| seller1, seller2 | SELLER |
| bidder1, bidder2 | BIDDER |

## Milestone M1

| M1 item | Status | Where |
|---|---|---|
| Topic accepted | P34 Online auction platform | — |
| Domain model (entity diagram) | Done | [docs/domain-model.md](docs/domain-model.md) |
| First ADR | Done | [docs/adr/0001-persistence-model.md](docs/adr/0001-persistence-model.md) |
| Empty project running with the database in Docker | Done | `compose.yaml`, start page on `http://localhost:8080` |
| Low-fidelity wireframes in Figma | Link: _TODO_ | Figma |
| Hosting platform chosen | **Render** (application, Docker) + **Neon** (managed PostgreSQL) | — |
| AI provider chosen | **Google Gemini (Flash model, free tier) via Spring AI 2.0** | — |

## Technology

- Java 25, Spring Boot 4.1 (Spring MVC, Thymeleaf, Bean Validation)
- PostgreSQL 17, Flyway, Spring Data JPA / Hibernate 7, HikariCP
- Spring Boot Actuator (health check)
- JUnit + Mockito
- Docker / Docker Compose

Planned: Spring Security 7, springdoc-openapi, Spring AI, Testcontainers, Quartz, JaCoCo, GitHub Actions.

## How to run

Requirements: JDK 25, Docker Desktop.

```bash
# 1. Start PostgreSQL (runs on localhost:5434)
docker compose up -d

# 2. Start the application (or run AuctionApplication in IntelliJ IDEA)
mvn spring-boot:run
```

Open <http://localhost:8080/auctions> for the auction screens.
<http://localhost:8080> shows the system status (PostgreSQL version, applied Flyway migrations,
seeded categories). Health check: <http://localhost:8080/actuator/health>.

Flyway applies the migrations and the demo data automatically on startup.


Run everything in Docker (database + application):

```bash
docker compose --profile app up --build
```

## Project structure

src/main/java/com/auction
├── domain/       JPA entities and enums
├── repository/   Spring Data repositories
├── service/      business logic and transactions
└── web/          controllers
    └── form/     form objects with Bean Validation
src/main/resources
├── db/migration/ Flyway SQL migrations (schema + seed data)
├── static/       CSS and JavaScript
├── templates/    Thymeleaf pages (auctions, lots, error, fragments)
└── messages.properties   texts and validation messages
src/test/java     unit tests (JUnit + Mockito)
docs/
├── adr/          architecture decision records
└── domain-model.md

## Advanced requirements (planned)

1. **Concurrent equal bids** — one accepted, one rejected; enforced by a partial unique index and proven by a test.
2. **Anti-sniping** — a bid in the final window extends `ends_at`.
3. **Proxy bidding** — the system bids for the user up to a hidden maximum.
4. **AI feature** — draft the lot description from the seller's notes and screen for prohibited categories; flagged lots wait for a moderator.

## Limitations / next steps

- No login yet: new auctions are assigned to the demo seller `seller1`.
- Texts are in English only; Croatian translation comes with i18n.

Next: Spring Security with roles and login (M3), REST API with ProblemDetail, bidding with the
concurrency rule, anti-sniping and proxy bidding, AI description draft and screening.