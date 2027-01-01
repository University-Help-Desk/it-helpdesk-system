# it-helpdesk-system
A Kanban-driven IT Help Desk and Service Request Management System developed for a Software Engineering semester project.

## Overview

A small IT service-desk application for a university IT unit. A requester submits a ticket;
IT staff classify and assign it, move it through a controlled lifecycle and monitor the
workload on a basic dashboard. The aim is one reliable end-to-end workflow built with a
disciplined, evidence-based process (Kanban, TDD, CI, peer review), not a full ITSM platform.

**MVP capabilities**

| Capability | Summary |
|---|---|
| Ticket creation | Submit title, description, category, request type and location |
| Classification | Priority is set by IT staff and starts as `Unset` |
| Assignment | Assign only to eligible IT technicians |
| Status lifecycle | Permitted transitions, resolution criteria, reopening limit |
| Deadlines | Response and resolution deadlines, overdue detection, automatic escalation (approved change CHG-01) |
| Dashboard | Counts of open, unassigned, overdue and resolved tickets |

Out of scope: automatic diagnosis, real e-mail/notifications, AI classification, enterprise
identity providers, multi-tenancy, asset management, paid cloud infrastructure.

## Status

The main workflow works in the browser: submit a ticket, assign it, work on it, resolve, confirm, reopen or cancel it,
with a history of every action and a dashboard for the manager. Known gaps are in the
[known limitations](docs/operations/known-limitations.md).
Track progress on the [project board](https://github.com/orgs/University-Help-Desk/projects/1).

## Technology stack

Java 21 · Spring Boot 4.2 · Thymeleaf · Maven · JUnit 5 · PostgreSQL · Flyway · Testcontainers · JaCoCo ·
GitHub Actions · Docker / Docker Compose (decisions DEC-006 and DEC-007 in the decision log).

## Repository layout

```
.github/            issue templates, PR template, CI workflow (workflows/ci.yml)
docs/
  process/          Kanban policy, Definition of Done, decisions, risks, defects, metrics
  requirements/     SRS, stakeholders, elicitation, catalog, traceability, change log
  architecture/     architecture description, ADRs, UML sources, toolchain
  testing/          test strategy, TDD evidence, fault injection, NFR checks
  operations/       setup, deployment, rollback, independent setup, CI failures
  evidence-index.md single index of course evidence
scripts/            local helper scripts (reset of the demo data, smoke test)
src/                application code and tests
```

## Getting started

Requires JDK 21 and a running Docker (tests and the local database use PostgreSQL 17 containers).
Maven is provided by the wrapper.

```bash
./mvnw verify            # build, run all tests, coverage report in target/site/jacoco/index.html
./mvnw spring-boot:run   # start on http://localhost:8080 (needs the local database, see below)
```

With Docker instead (application + PostgreSQL, no JDK needed):

```bash
cp -n .env.example .env && docker compose up --build -d   # -n keeps an existing .env
docker compose down -v   # stop and reset: deletes the database data
```

Load synthetic demo tickets into the running local database (deletes its current data):

```bash
scripts/reset-demo-data.sh
```

Full instructions: [docs/operations/setup-guide.md](docs/operations/setup-guide.md).
How to use the application, per role: [quick-start user guide](docs/operations/user-guide.md).

Sign in with a synthetic seed user (for example `requester1`); see the
[setup guide](docs/operations/setup-guide.md#sign-in-and-seeded-users-bl-25-25).

## Contributing

Read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a branch. In short: one issue per short-lived
branch, issue ID in branch/commit/PR, tests first for business rules, and review by another member
before merge.

## Data and secrets

Only synthetic data is used. Never commit passwords, tokens, `.env` files, production data or real
support records.
