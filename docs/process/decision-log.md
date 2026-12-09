# Decision Log

Team and project decisions with source and rationale. Architecture decisions are recorded as ADRs in
[../architecture/adr/](../architecture/adr/).

| ID | Date | Decision | Rationale / options considered | Decided by | Status |
|---|---|---|---|---|---|
| DEC-001 | – | Official project start, checkpoint and final delivery dates | Team target is 1 Jan 2027; the course defines a maximum six-week window with weekly checkpoints. Must be confirmed in writing by the instructor (#1). | Instructor | **Open** |
| DEC-002 | 2026-12-08 | Repository access via org team `developers` with write permission on `it-helpdesk-system` | Org default permission is read, which prevents members from pushing branches. A team keeps access manageable. | Repository admin | Accepted |
| DEC-003 | 2026-12-08 | Keep the repository private; enforce review and CI rules as an explicit team policy | Branch protection and rulesets are unavailable for private repositories on the GitHub Free plan. Making the repository public was the alternative. The course allows a documented equivalent policy. | Repository admin | Accepted – to be confirmed by all members |
| DEC-004 | 2026-12-08 | Merge commits only (squash and rebase disabled); delete head branches after merge | Keeps Red/Green/Refactor commits in `main` history as TDD evidence. | Repository admin | Accepted |
| DEC-005 | 2026-12-08 | Work management in GitHub Projects instead of Jira | Course accepts an equivalent board that preserves policies, owners and history; keeps issues, PRs and board in one place. | Team | Proposed |
| DEC-006 | – | Technology stack (Java 21, Spring Boot, Maven, JUnit 5, PostgreSQL, GitHub Actions, Docker Compose) | Compliant with course constraints (Java + JUnit, Docker for server apps, CI as code). | Team | **Open** (D2) |
| DEC-007 | – | Frontend approach (server-rendered pages vs SPA vs API-only) | Affects scope and acceptance-test level. | Team | **Open** (D4) |
| DEC-008 | – | Authentication for Requester / Technician / Manager roles | Enterprise identity provider is out of scope. | Team | **Open** (D5) |
| DEC-009 | – | Priority-based escalation: baseline feature or course change challenge | Course expects the change to affect an already implemented rule. | Team + instructor | **Open** (D6) |
| DEC-010 | 2026-12-09 | Member roles A–D and review rotation (Kanban policy section 9) | Roles from the team guide, confirmed at the task-distribution meeting. Rotation: in periods 1–3 every member reviews every other member once, so knowledge spreads and reviews do not queue on one person. | Team | Proposed – agreed via PR #67 |
