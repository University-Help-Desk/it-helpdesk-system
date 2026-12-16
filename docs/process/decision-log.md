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
| DEC-006 | 2026-12-09 | Technology stack: Java 21, Spring Boot 4.2.0 (latest GA on 9 Dec 2026, D9), Maven, JUnit 5, PostgreSQL, GitHub Actions, Docker Compose | Compliant with course constraints (Java + JUnit, Docker for server apps, CI as code). Confirmed at team meeting. | Team | Accepted |
| DEC-007 | 2026-12-09 | Frontend: server-rendered Thymeleaf pages in the Spring Boot application | One application, one image and one CI build; a separate SPA would add a second build and API contract the six-week scope cannot absorb. API-only was rejected because the requester needs usable pages. | Team | Accepted |
| DEC-008 | – | Authentication for Requester / Technician / Manager roles | Enterprise identity provider is out of scope. | Team | **Open** (D5) |
| DEC-009 | – | Priority-based escalation: baseline feature or course change challenge | Course expects the change to affect an already implemented rule. | Team + instructor | **Open** (D6) |
| DEC-010 | 2026-12-09 | Member roles A–D and review rotation (Kanban policy section 9) | Roles from the team guide, confirmed at the task-distribution meeting. Rotation: in periods 1–3 every member reviews every other member once, so knowledge spreads and reviews do not queue on one person. | Team | Proposed – agreed via PR #67 |
| DEC-011 | 2026-12-09 | Client = Efe (Simulated – role-played University IT Manager, external to team); Independent reviewer = Ömer (external peer, not the client) | A real university IT unit representative was unavailable within the compressed project window (8 Dec – 1 Jan). Per assignment §2 and #3, an external non-team role-player acts as the simulated IT Manager and a separate external peer serves as independent reviewer for #11. | Ahmet Murat Akarsu | Proposed |
| DEC-014 | 2026-12-16 | Diagrams are written as Mermaid text in Markdown; GitHub's built-in Mermaid rendering is the rendered form (plan reference D10) | Mermaid is already used for the state diagram (#18); text diagrams can be diffed and reviewed in PRs and need no extra tool. A separate exported SVG/PNG is made only if the report (#13) needs one. | Rıdvan Şevki Karslı (author of #16) | Proposed – agreed via PR #83 |
