# TDD-04 – Deadline and overdue rules (SR-13, SR-14 v1.0 / #31)

| | |
|---|---|
| Cycle | TDD-04, with the follow-up cycles TDD-04b and TDD-04c |
| Requirements | SR-13 (deadlines), SR-14 version 1.0 (warning and overdue) |
| Specification | [FS-02](../../requirements/specifications/FS-02-deadline-overdue.md) sections 2, 3, 4 and 6; [DT-01](../../requirements/specifications/DT-01-decision-table.md) part A |
| Issue / branch | #31 (BL-31) / `feat/31-SR-14-response-deadline` |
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

The results in the table are the local runs of the three deadline test classes, except for the last row. TDD-04b has no
separate refactoring step: the clean-up followed at the end of TDD-04c.

## What each cycle added

| Cycle | Rule | Tests |
|---|---|---|
| TDD-04 | A High ticket is overdue strictly after 1 hour (A-16) | `ResponseDeadlineTest` |
| TDD-04b | Targets of all priorities; only business time counts; weekends and public holidays are skipped; a Critical campus-wide outage counts 24/7; no deadline while the priority is Unset | `BusinessTimeDeadlineTest` |
| TDD-04c | State of the response and the resolution deadline: on track, warning at 80 %, overdue, met, breached; a current time before the submission is rejected (E-10) | `SlaStateTest` |

## Why the RED results are valid

All failures are assertion failures caused by the missing rule. The code compiled, and there were no errors.

```text
TDD-04   ResponseDeadlineTest.highTicketIsOverdueOneSecondAfterTheResponseDeadline:43 expected: <true> but was: <false>
TDD-04b  High on Friday evening skips the weekend ==> expected: <Optional[2027-01-11T06:00:00Z]> but was: <Optional[2027-01-08T15:00:00Z]>
TDD-04c  High one second after the deadline ==> expected: <OVERDUE> but was: <ON_TRACK>
```

Times in the output are UTC (Istanbul time minus 3 hours).

## Notes

- The refactoring of TDD-04c removed `isResponseOverdue` from the first cycle, because it did not know business time.
  The three tests of the first cycle keep their times and now check `responseState`.
- Three tests were added after the cycles and passed at once: lowering the priority (R-07), clearing the outage flag
  (R-08) and lowering a Critical outage ticket (DT-01 R10, added after the review of PR #120) can clear `Overdue`. They
  need no extra code, because the state is always calculated from the current values.
- Not implemented yet: the pause while a ticket is `Waiting for Requester` (SR-08, FS-02 R-04, DT-01 R2) and the
  continued clock after a reopen (FS-02 R-09). Both need the times of the status changes, which are not stored yet (#30). This work is tracked in #122.
