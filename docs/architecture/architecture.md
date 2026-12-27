# Architecture Description

| | |
|---|---|
| Work item | #15 (BL-15) |
| Status | Draft v0.1 – describes the planned structure; updated as the code grows |
| Stack | Java 21, Spring Boot 4.2.0, Maven, JUnit 5, PostgreSQL, Docker Compose, GitHub Actions (DEC-006); server-rendered Thymeleaf pages (DEC-007) |

## 1. Context and constraints

One Spring Boot application serves the web pages and holds all business rules. A relational database stores
tickets, users and audit history. There are no external systems: e-mail, notifications and identity
providers are out of scope (README, ELI-01 AS-01, AS-03).

Constraints that shape the design:

- **Testability of time rules.** Deadlines, 3-day and 7-day rules and the reopen window must be testable
  without waiting (assignment §4, ELI-01 AS-04).
- **Rules before framework.** Core rules (transitions, permissions, reopening, deadlines) are developed
  test-first and must be testable without starting Spring or a database.
- **One deployable unit.** One image and one CI build (DEC-007).
- **Authentication** uses Spring Security form login with seeded synthetic users (DEC-008, proposed); the application layer only needs "the current user and role" as input (`CurrentUser`).

## 2. Components and responsibilities

The code is split into four packages that already exist in the skeleton.

| Package | Responsibility | Depends on |
|---|---|---|
| `web` | HTTP and Thymeleaf pages: reads input, validates its format, calls the application layer, shows results and error messages. Contains no business rules. | `application` |
| `application` | Use cases (`TicketService`): create ticket, change status, assign, reopen, dashboard counts. Loads and saves tickets, calls domain rules, writes the audit entry, runs one transaction per use case. | `domain` |
| `domain` | Business rules and concepts: `Ticket`, `Status`, `Priority`, `Role`, transition rules (FS-01), reopen limits, SLA deadlines, repository interfaces (time comes from `java.time.Clock`, ADR-002). Pure Java; no Spring, no database. | nothing |
| `persistence` | Implements the repository interfaces with PostgreSQL; maps tickets, users and audit entries to tables. | `domain` |
| `security` | Spring Security configuration (form login, page access by role), the seed-file `UserDirectory` and the mapping from Spring authorities to the domain `Role` (`AuthorityRoleMapping`). Business permissions stay in `domain`. | `application`, `domain` |

Dependencies point inwards: `web → application → domain ← persistence`; `security` sits next to `web` and gives the application layer the current user.

## 3. Interfaces

| Interface | Kind | Description |
|---|---|---|
| Browser ↔ `web` | HTTP, HTML forms | Requester, Technician and Manager use the same application with role-specific pages. |
| `application` → `domain` repositories | Java interface (`TicketRepository`, `UserRepository`) | Implemented in `persistence`; replaced by in-memory versions in unit tests. |
| Time source | `java.time.Clock` (JDK) | Injected where time is needed; production uses `Clock.systemUTC()`, tests use `Clock.fixed()` or `Clock.offset()` (ADR-002). |
| Health check | `GET /actuator/health` | Used by the smoke test and the deployment check. |
| Database | PostgreSQL via JDBC | Started with Docker Compose next to the application. |

## 4. Runtime view (short)

*Change status:* page → `web` checks format → `TicketService` with the ticket id and the version the user saw →
loads ticket, rejects an older version (ADR-003) → domain rule checks role, guard and time (FS-01) → on success the ticket and an audit entry are
saved in one transaction; on failure nothing is saved and an error code is returned to the page.

Sequence diagrams for create ticket (SD-1) and a failure path (SD-2) are in #17.

## 5. Decisions and trade-offs

| ADR | Decision | Status |
|---|---|---|
| [ADR-001](adr/ADR-001-business-rules-in-domain-layer.md) | Business rules live in a framework-free domain layer | Proposed |
| [ADR-002](adr/ADR-002-injectable-clock.md) | Time comes from an injected `java.time.Clock` | Proposed |
| [ADR-003](adr/ADR-003-optimistic-locking.md) | Concurrent changes are detected with optimistic locking | Proposed |

Related earlier decisions: DEC-006 (stack), DEC-007 (Thymeleaf instead of a separate SPA).

## 6. Open points

- Login users come from a seed file and are not yet linked to `users.id` in the database (#108); DEC-008 is still to be confirmed by the team.
- Whether the SLA targets become configuration or database data (ELI-01 F-06); today they are in `SlaRules`. The public holidays are configuration (`helpdesk.public-holidays`, FS-02 A-13); only whole days are supported, so the half days before the religious holidays and before 29 October count as business time.
- Escalation design depends on DEC-009 (course change challenge).
