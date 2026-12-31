# Risk Register

Likelihood and impact: Low / Medium / High. The owner is one person who watches the risk and starts the
mitigation; it does not mean the owner fixes it alone.
Review the top 3 risks at every checkpoint and record the result in the review history below.

| ID | Risk | Owner | Likelihood | Impact | Mitigation | Status | Last review |
|---|---|---|---|---|---|---|---|
| RISK-01 | The schedule is compressed to 8 Dec 2026 – 1 Jan 2027 (CP1–CP6 in about 3.5 weeks instead of six) and covers the holiday period; checkpoints have little slack | Cem Ayyıldız | High | High | Instructor accepted a compressed schedule for Kanban teams on 9 Dec 2026 (DEC-001, #1); checkpoint dates are the team's working schedule; keep the MVP to the core ticket workflow; CI and TDD from week 1; defer escalation dashboard extras first if behind | Open | 2026-12-09 |
| RISK-02 | No technical branch protection (unavailable while the repository was private on the Free plan; public since 31 Dec 2026, DEC-016, protection not configured); unreviewed or red-CI merges are possible | Turhan Gündüzoğlu | Medium | Medium | Team policy DEC-003; PR template checklist; weekly check of PRs merged without approval or green CI, reported in the flow report (e.g. #70/#71 were opened before CI reached `main` and had 0 checks until updated) | Open | 2026-12-10 |
| RISK-03 | GitHub Actions minutes quota for private repositories may run out (Testcontainers, Docker builds); CI runs on every push to every branch and runs are not cancelled | Cem Ayyıldız | Medium | Medium | Maven cache; no run cancellation (kept for TDD evidence, PR #69); skip heavy jobs for docs-only changes; check usage weekly and re-rate at CP2 | Open | 2026-12-10 |
| RISK-04 | Client / role-player not available for the interview and weekly feedback | Ahmet Murat Akarsu | Medium | High | Name the role-player early (#3); fix interview date (11 Dec); log unanswered questions with assumptions | Open | 2026-12-09 |
| RISK-05 | Business rule details (priorities, deadlines, reopen limit, Resolved vs Closed) stay unknown and block TDD of core rules | Ahmet Murat Akarsu | Medium | High | Ask in the first interview; bring the open questions from ELI-02 (#5); record assumptions; keep thresholds configurable | Open | 2026-12-09 |
| RISK-06 | Members are less available over the holidays (around 24 Dec – 1 Jan), so work and reviews stall near CP5–CP6 | Turhan Gündüzoğlu | High | Medium | Each member states unavailable days on the board by 13 Dec; plan Must items to finish before 25 Dec; review rotation backup rule (any non-author after 24 h) | Open | 2026-12-09 |
| RISK-07 | Limited team experience with Spring Boot, Testcontainers and Docker slows implementation and CI | Cem Ayyıldız | Medium | Medium | Walking skeleton and setup guide first (#22); short pairing session per member on the skeleton; keep one known-good build command (`./mvnw verify`) | Open | 2026-12-09 |
| RISK-08 | Reviews pile up on one person or PRs wait in Review, breaking the Review WIP limit of 2 | Turhan Gündüzoğlu | High | Medium | Review rotation (Kanban policy 9.1); 24 h response rule; ageing Review items discussed at each coordination check. Occurred: Review at 3/2 from 9 Dec 16:16 and 4/2 on 10 Dec 11:00–13:16 (Turhan's flow log); #69 reviewed and merged, #70/#71 reviewed on 10 Dec | Occurred – being mitigated | 2026-12-10 |
| RISK-09 | The client does not answer follow-up questions after the first interview, so requirement changes and validation are delayed | Ahmet Murat Akarsu | Medium | High | Agree a weekly feedback slot in the first interview; send questions in writing with a reply date; record assumption and decision when no answer comes | Open | 2026-12-09 |
| RISK-10 | Early PRs were stacked on each other (#67 → #68 → #69) while `main` held only the initial commit | Cem Ayyıldız | – | – | All three merged on 10 Dec; `main` now has the skeleton and CI. Lesson: re-linking stacked PRs made the automation move #22 from Done back to Review (fixed by hand, logged for the defect log) – avoid stacking PRs | Closed | 2026-12-10 |
| RISK-11 | TDD Red revisions are lost when head branches are deleted after merge, so cycles cannot be shown at the defense | Rıdvan Şevki Karslı | Medium | High | Evidence tags `tdd/TDD-NN-red|green|refactor` pushed at each step (CONTRIBUTING §4); record each cycle in `docs/testing/tdd-evidence/` the same day | Open | 2026-12-09 |

## Review history

Top risks re-checked at each checkpoint. Write the new likelihood/impact or "no change", and update *Last review* above.

| Risk | Initial (9 Dec) | CP2 (13 Dec) | CP3 (19 Dec) | CP4 (25 Dec) | CP5 (29 Dec) | CP6 (1 Jan) |
|---|---|---|---|---|---|---|
| RISK-01 | High / High | | | | | |
| RISK-04 | Medium / High | | | | | |
| RISK-05 | Medium / High | | | | | |
| RISK-06 | High / Medium | | | | | |
| RISK-10 | High / Medium | Closed (10 Dec) | | | | |
