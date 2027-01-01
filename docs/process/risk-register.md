# Risk Register

Likelihood and impact: Low / Medium / High. The owner is one person who watches the risk and starts the
mitigation; it does not mean the owner fixes it alone.
Review the top 3 risks at every checkpoint and record the result in the review history below.

| ID | Risk | Owner | Likelihood | Impact | Mitigation | Status | Last review |
|---|---|---|---|---|---|---|---|
| RISK-01 | The schedule is compressed to 8 Dec 2026 – 1 Jan 2027 (CP1–CP6 in about 3.5 weeks instead of six) and covers the holiday period; checkpoints have little slack | Cem Ayyıldız | High | High | Instructor accepted a compressed schedule for Kanban teams on 9 Dec 2026 (DEC-001, #1); checkpoint dates are the team's working schedule; keep the MVP to the core ticket workflow; CI and TDD from week 1; defer escalation dashboard extras first if behind | Occurred – managed | 2027-01-01 |
| RISK-02 | No technical branch protection (unavailable while the repository was private on the Free plan; public since 31 Dec 2026, DEC-016, protection not configured); unreviewed or red-CI merges are possible | Turhan Gündüzoğlu | Medium | Medium | Team policy DEC-003; PR template checklist; weekly check of PRs merged without approval or green CI, reported in the flow report (e.g. #70/#71 were opened before CI reached `main` and had 0 checks until updated) | Did not occur – residual risk accepted | 2027-01-01 |
| RISK-03 | GitHub Actions minutes quota for private repositories may run out (Testcontainers, Docker builds); CI runs on every push to every branch and runs are not cancelled | Cem Ayyıldız | Medium | Medium | Maven cache; no run cancellation (kept for TDD evidence, PR #69); skip heavy jobs for docs-only changes; check usage weekly and re-rate at CP2 | Closed | 2027-01-01 |
| RISK-04 | Client / role-player not available for the interview and weekly feedback | Ahmet Murat Akarsu | Medium | High | Name the role-player early (#3); fix interview date (11 Dec); log unanswered questions with assumptions | Closed | 2027-01-01 |
| RISK-05 | Business rule details (priorities, deadlines, reopen limit, Resolved vs Closed) stay unknown and block TDD of core rules | Ahmet Murat Akarsu | Medium | High | Ask in the first interview; bring the open questions from ELI-02 (#5); record assumptions; keep thresholds configurable | Closed | 2027-01-01 |
| RISK-06 | Members are less available over the holidays (around 24 Dec – 1 Jan), so work and reviews stall near CP5–CP6 | Turhan Gündüzoğlu | High | Medium | Each member states unavailable days on the board by 13 Dec; plan Must items to finish before 25 Dec; review rotation backup rule (any non-author after 24 h) | Closed | 2027-01-01 |
| RISK-07 | Limited team experience with Spring Boot, Testcontainers and Docker slows implementation and CI | Cem Ayyıldız | Medium | Medium | Walking skeleton and setup guide first (#22); short pairing session per member on the skeleton; keep one known-good build command (`./mvnw verify`) | Closed | 2027-01-01 |
| RISK-08 | Reviews pile up on one person or PRs wait in Review, breaking the Review WIP limit of 2 | Turhan Gündüzoğlu | High | Medium | Review rotation (Kanban policy 9.1); 24 h response rule; ageing Review items discussed at each coordination check. Occurred: Review at 3/2 from 9 Dec 16:16 and 4/2 on 10 Dec 11:00–13:16 (Turhan's flow log); #69 reviewed and merged, #70/#71 reviewed on 10 Dec | Occurred – reduced | 2027-01-01 |
| RISK-09 | The client does not answer follow-up questions after the first interview, so requirement changes and validation are delayed | Ahmet Murat Akarsu | Medium | High | Agree a weekly feedback slot in the first interview; send questions in writing with a reply date; record assumption and decision when no answer comes | Closed | 2027-01-01 |
| RISK-10 | Early PRs were stacked on each other (#67 → #68 → #69) while `main` held only the initial commit | Cem Ayyıldız | – | – | All three merged on 10 Dec; `main` now has the skeleton and CI. Lesson: re-linking stacked PRs made the automation move #22 from Done back to Review (fixed by hand, logged for the defect log) – avoid stacking PRs | Closed | 2026-12-10 |
| RISK-11 | TDD Red revisions are lost when head branches are deleted after merge, so cycles cannot be shown at the defense | Rıdvan Şevki Karslı | Medium | High | Evidence tags `tdd/TDD-NN-red|green|refactor` pushed at each step (CONTRIBUTING §4); record each cycle in `docs/testing/tdd-evidence/` the same day | Closed | 2027-01-01 |

## Review history

The register asked for a review of the top risks at every checkpoint. CP2 to CP5 were not recorded, apart from RISK-10.
We leave these columns empty instead of filling them in afterwards. At CP6 each owner reviewed their risks.

| Risk | Initial (9 Dec) | CP2 (13 Dec) | CP3 (19 Dec) | CP4 (25 Dec) | CP5 (29 Dec) | CP6 (1 Jan) |
|---|---|---|---|---|---|---|
| RISK-01 | High / High | | | | | Occurred, managed |
| RISK-04 | Medium / High | | | | | Did not occur, closed |
| RISK-05 | Medium / High | | | | | Did not occur, closed |
| RISK-06 | High / Medium | | | | | Low / Medium, did not occur, closed |
| RISK-10 | High / Medium | Closed (10 Dec) | | | | Closed since 10 Dec |

The other risks were not in the top list and have only the result of CP6 below.

### Results at CP6 (1 Jan 2027)

| Risk | Owner | Result |
|---|---|---|
| RISK-01 | Cem | Occurred, managed. The core workflow was finished and v1.0.1 was released on 31 Dec. The dashboard extras were deferred to v2. |
| RISK-02 | Turhan | Low / Medium. Did not occur: all 95 merged pull requests (#67 to #173) had the approval of another member before the merge. The risk itself remains, because branch protection is still not switched on and only the team policy prevents such a merge. |
| RISK-03 | Cem | Closed. It did not stop the work; CI ran until the release. The quota for private repositories no longer applies, because the repository is public since 31 Dec (DEC-016). |
| RISK-04 | Ahmet | Closed. Did not occur: the simulated client was available for the interview (ELI-01, 9 Dec), the baseline review (REV-01) and both change approvals (CF-01 on 25 Dec, CF-02 on 29 Dec). |
| RISK-05 | Ahmet | Closed. Did not occur: priorities, deadlines, the reopen limit and the status rules were settled in ELI-01, DEC-013 and DEC-014 and confirmed in REV-01, so TDD-01 to TDD-05 were not blocked. |
| RISK-06 | Turhan | Low / Medium, closed. Work and reviews did not stall: the longest wait for a first review of the 56 pull requests opened since 24 Dec was 19.6 h (#139), compared with 52.4 h before (#78). One part of the mitigation failed: the Must items were not finished before 25 Dec, when 37 of 71 cards were still open. On 1 Jan at 14:21, 73 of 77 cards are done. |
| RISK-07 | Cem | Closed. The skeleton, CI, the Docker setup and the integration tests are done. The setup from a clean clone on Windows worked (#153). |
| RISK-08 | Turhan | Medium / Medium. Occurred, reduced: Review was over its limit for 39 h 56 min without a break on 22 and 23 Dec. The share of time over the limit fell from 83 % (week 02, before policy v1.1) to 25 % (week 03) and 6 % (week 04). The load stayed uneven: of the 56 first reviews since 24 Dec, Cem wrote 22 and Ahmet 6. |
| RISK-09 | Ahmet | Closed. Did not occur: the baseline review and both change requests (CHG-01 on 25 Dec, CHG-02 on 29 Dec) were answered on time. |
| RISK-10 | Cem | Closed since 10 Dec. |
| RISK-11 | Rıdvan | Closed. Did not occur: the red, green and refactor tags of TDD-01 to TDD-05 are on GitHub, and every cycle is in the [TDD register](../testing/tdd-evidence/README.md). |
