# TDD-04 – Deadline and overdue rules (SR-13, SR-14 v1.0 / #31)

| | |
|---|---|
| Cycle | TDD-04, with the follow-up cycles TDD-04b, TDD-04c and TDD-04d |
| Requirements | SR-13 (deadlines), SR-14 version 1.0 (warning and overdue), SR-08 (pause, TDD-04d) |
| Specification | [FS-02](../../requirements/specifications/FS-02-deadline-overdue.md) sections 2, 3, 4 and 6; [DT-01](../../requirements/specifications/DT-01-decision-table.md) part A |
| Issue / branch | #31 (BL-31) / `feat/31-SR-14-response-deadline`; TDD-04d: #122 / `feat/122-SR-13-sla-pause-reopen` |
| Owner | Turhan Gündüzoğlu |
| AI assistance | Tests and code were drafted with Claude; Turhan ran every step and committed it (see the [AI assistance log](../../process/ai-assistance-log.md)) |
| Environment | JDK 21, `./mvnw -B test` on macOS; each step also ran in GitHub Actions |

SR-14 version 1.0 is implemented on purpose. The approved change CHG-01 (automatic escalation) replaces it in #32.

## Revisions

| Cycle | Step | Commit | Tag | Result | CI |
|---|---|---|---|---|---|
| TDD-04 | RED | [`835e13a`](https://github.com/University-Help-Desk/it-helpdesk-system/commit/835e13a) | `tdd/TDD-04-red` | 3 tests, 1 failure | [CI run](https://github.com/University-Help-Desk/it-helpdesk-system/actions/runs/51773143790) |
| TDD-04 | GREEN | [`54c3549`](https://github.com/University-Help-Desk/it-helpdesk-system/commit/54c3549) | `tdd/TDD-04-green` | 3 tests, 0 failures | [CI run](https://github.com/University-Help-Desk/it-helpdesk-system/actions/runs/51773383175) |
| TDD-04 | REFACTOR | [`04860b2`](https://github.com/University-Help-Desk/it-helpdesk-system/commit/04860b2) | `tdd/TDD-04-refactor` | 3 tests, 0 failures | [CI run](https://github.com/University-Help-Desk/it-helpdesk-system/actions/runs/51773500905) |
| TDD-04b | RED | [`31fae84`](https://github.com/University-Help-Desk/it-helpdesk-system/commit/31fae84) | `tdd/TDD-04b-red` | 13 tests, 9 failures | [CI run](https://github.com/University-Help-Desk/it-helpdesk-system/actions/runs/51841626756) |
| TDD-04b | GREEN | [`fad5ca6`](https://github.com/University-Help-Desk/it-helpdesk-system/commit/fad5ca6) | `tdd/TDD-04b-green` | 13 tests, 0 failures | [CI run](https://github.com/University-Help-Desk/it-helpdesk-system/actions/runs/51841847209) |
| TDD-04c | RED | [`1d6a9ec`](https://github.com/University-Help-Desk/it-helpdesk-system/commit/1d6a9ec) | `tdd/TDD-04c-red` | 32 tests, 17 failures | [CI run](https://github.com/University-Help-Desk/it-helpdesk-system/actions/runs/51842157311) |
| TDD-04c | GREEN | [`624b62f`](https://github.com/University-Help-Desk/it-helpdesk-system/commit/624b62f) | `tdd/TDD-04c-green` | 32 tests, 0 failures | [CI run](https://github.com/University-Help-Desk/it-helpdesk-system/actions/runs/51842275944) |
| TDD-04c | REFACTOR | [`e408f49`](https://github.com/University-Help-Desk/it-helpdesk-system/commit/e408f49) | `tdd/TDD-04c-refactor` | full `./mvnw -B verify`: 345 tests, 0 failures | [CI run](https://github.com/University-Help-Desk/it-helpdesk-system/actions/runs/51842596962) |
| TDD-04d | RED | [`22af226`](https://github.com/University-Help-Desk/it-helpdesk-system/commit/22af226) | `tdd/TDD-04d-red` | `SlaPauseTest`: 15 tests, 14 failures | [CI run](https://github.com/University-Help-Desk/it-helpdesk-system/actions/runs/52114779688) |
| TDD-04d | GREEN | [`c219659`](https://github.com/University-Help-Desk/it-helpdesk-system/commit/c219659) | `tdd/TDD-04d-green` | four deadline test classes: 50 tests, 0 failures | [CI run](https://github.com/University-Help-Desk/it-helpdesk-system/actions/runs/52114998105) |

The results in the table are the local runs of the three deadline test classes, except for the last row of TDD-04c and
the rows of TDD-04d. TDD-04b has no separate refactoring step: the clean-up followed at the end of TDD-04c. TDD-04d has
none either: the next commit [`a9043fc`](https://github.com/University-Help-Desk/it-helpdesk-system/commit/a9043fc) lets the dashboard use the rule and is new behaviour, not a refactoring. The full
`./mvnw -B verify` after it: 402 unit tests and 64 integration tests, 0 failures.

## What each cycle added

| Cycle | Rule | Tests |
|---|---|---|
| TDD-04 | A High ticket is overdue strictly after 1 hour (A-16) | `ResponseDeadlineTest` |
| TDD-04b | Targets of all priorities; only business time counts; weekends and public holidays are skipped; a Critical campus-wide outage counts 24/7; no deadline while the priority is Unset | `BusinessTimeDeadlineTest` |
| TDD-04c | State of the response and the resolution deadline: on track, warning at 80 %, overdue, met, breached; a current time before the submission is rejected (E-10) | `SlaStateTest` |
| TDD-04d | The clock stands still while the ticket waits for the requester (R-04) and between resolved and reopened (R-09); a priority change during the pause uses only the time before it (A-19) | `SlaPauseTest` |

## Why the RED results are valid

All failures are assertion failures caused by the missing rule. The code compiled, and there were no errors.

```text
TDD-04   ResponseDeadlineTest.highTicketIsOverdueOneSecondAfterTheResponseDeadline:43 expected: <true> but was: <false>
TDD-04b  High on Friday evening skips the weekend ==> expected: <Optional[2027-01-11T06:00:00Z]> but was: <Optional[2027-01-08T15:00:00Z]>
TDD-04c  High one second after the deadline ==> expected: <OVERDUE> but was: <ON_TRACK>
TDD-04d  SlaPauseTest.pauseMovesTheResolutionDeadlineByThePausedTime:42 expected: <Optional[2027-01-04T13:30:00Z]> but was: <Optional[2027-01-04T11:00:00Z]>
```

Times in the output are UTC (Istanbul time minus 3 hours).

## Notes

- The refactoring of TDD-04c removed `isResponseOverdue` from the first cycle, because it did not know business time.
  The three tests of the first cycle keep their times and now check `responseState`.
- Three tests were added after the cycles and passed at once: lowering the priority (R-07), clearing the outage flag
  (R-08) and lowering a Critical outage ticket (DT-01 R10, added after the review of PR #120) can clear `Overdue`. They
  need no extra code, because the state is always calculated from the current values.
- One test of TDD-04d passed already in RED: a ticket that is overdue before the pause stays overdue. It protects
  behaviour that was correct before.
- TDD-04d also corrected a defect found while writing the tests: after a reopen, `Ticket.escalateIfOverdue` still used the
  time of the previous resolution, so a reopened ticket never counted as late (`reopenedTicketIsEscalatedAfterItsNewDeadline`).
- Not part of these cycles: the automatic closing after 3 business days without a reply (SR-08, FS-01 T-05). It was
  implemented later in #144 (PR #148).
