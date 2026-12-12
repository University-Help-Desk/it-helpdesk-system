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
| 2026-12-09 | Rıdvan Şevki Karslı | Claude (Anthropic) | Source search and first draft of ELI-02 document analysis; first draft of risk register update and PR #67 review notes | PR for #5, PR for #14 | 10 Dec: all sources re-opened (with Claude) after Turhan's review in PR #70 and each finding compared with its source | S1 (Manchester) link dead → replaced by Saint Louis University; S2 removed from F-08 (outdated SLA columns); sources of F-02, F-04, F-06, F-17, D-04 updated; section 8 filled from ELI-01; own-university row removed until the page is added |
| 2026-12-09 | Ahmet Murat Akarsu | Antigravity (Gemini) | Draft stakeholder register (STK-01..STK-06) and DEC-011 based on assignment §2 and issue #3 | `docs/requirements/stakeholder-register.md`, `docs/process/decision-log.md` (#3) | Checked against assignment §2 and #3 acceptance criteria (≥3 roles, operator, affected non-user, simulated client explicitly marked, separate independent reviewer) | Aligned STK-01..STK-03 permissions with ELI-01 interview outcomes |
