# AI Assistance Log

The course requires recording the purpose and important outputs of generative AI or other assistance
adopted in requirements, tests, code or documentation, how they were verified, and substantial corrections.
Each member remains responsible for explaining submitted work.

| Date | Member | Tool | Purpose | Output adopted (link) | Verification performed | Corrections made |
|---|---|---|---|---|---|---|
| 2026-12-08 | Cem Ayyıldız | Claude Code (Claude) | Analyse the assignment brief and the team guide; draft the setup proposal and backlog; create work items and milestones | Issues #1–#66, milestones CP1–CP6 | _Cem to complete_ | _Cem to complete_ |
| 2026-12-08 | Cem Ayyıldız | Claude Code (Claude) | Repository standards and documentation skeleton (README, CONTRIBUTING, issue/PR templates, Kanban policy, Definition of Done, `docs/` structure) | PR #67 | Team review in PR #67 | _Cem to complete_ |
| 2026-12-09 | Cem Ayyıldız | Claude Code (Claude) | Compress checkpoints CP1–CP6 into 8 Dec 2026 – 1 Jan 2027 and set milestone due dates | Milestones CP1–CP6 | Each checkpoint's evidence list compared with assignment section 10; team agreement in the group chat | None |
| 2026-12-09 | Cem Ayyıldız | Claude Code (Claude) | Walking skeleton: project generated with start.spring.io (Spring Boot 4.2.0), layered packages, home page, health endpoint, tests, setup guide | PR #68 (#22) | `./mvnw verify` (4 tests pass); jar started and `/actuator/health` = UP checked with curl; peer review | Generated version id `4.2.0.RELEASE` does not exist in Maven Central; changed to `4.2.0` |
| 2026-12-09 | Cem Ayyıldız | Claude Code (Claude) | CI workflow and test-summary script | PR #69 (#44) | Script run against real, failing and missing test reports; first GitHub Actions run green | None |
| 2026-12-09 | Cem Ayyıldız | Claude Code (Claude) | Step-by-step "How to do it" sections and owners for 29 work items (#1–#20, #23, #25, #27, #37, #49, #60–#63) | Issue descriptions | Each owner checks their items against the assignment brief and comments on the issue if something is wrong | _Owners to record_ |
| 2026-12-09 | Cem Ayyıldız | Claude Code (Claude) | Review rotation (Kanban policy section 9.1) | PR #67 | Checked that in periods 1–3 every member reviews every other member once; agreement of all members in PR #67 | None |
| 2026-12-09 | Ahmet Murat Akarsu | Antigravity (Gemini) | Translate and structure ELI-01 interview notes into findings, assumptions, unresolved questions and requirement candidates | `docs/requirements/elicitation/ELI-01-interview.md` (#4) | Verified every response against actual interview notes with Efe and Rıdvan; checked alignment with #4 acceptance criteria and ELI-02 Q-01..Q-11 | Confirmed 36-minute duration and Rıdvan's participation; separated MVP scope assumptions from client statements |
