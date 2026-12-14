# TDD Evidence Register

At least five representative Red–Green–Refactor cycles; every member owns at least one.

| Cycle | Requirement / issue | Owner(s) | Test description | RED revision + output | GREEN revision + output | REFACTOR revision or reason | Why RED showed missing behavior |
|---|---|---|---|---|---|---|---|

Rules: output must come from running the RED revision (saved log or CI run); environment failures are not
valid RED evidence; preserve revisions with `tdd/TDD-NN-red|green|refactor` tags.

| TDD-03 | SR-05 / #27 | Rıdvan Şevki Karslı | A status change not in the FS-01 allowed list (Open→Closed) is rejected and the status stays unchanged (`TicketLifecycleTest`) | [`c5293a6`](https://github.com/University-Help-Desk/it-helpdesk-system/commit/c5293a6b043df7a0c5bd4be50bf630026b6014f4); saved `./mvnw test` log: `Tests run: 5, Failures: 1`, `org.opentest4j.AssertionFailedError: Expected edu.university.helpdesk.domain.InvalidTransitionException to be thrown, but nothing was thrown.` | [`c0c412f`](https://github.com/University-Help-Desk/it-helpdesk-system/commit/c0c412f8ea5ebf50721a97ed37a508a4ce7142bf); `Tests run: 5, Failures: 0`, BUILD SUCCESS | [`b55978e`](https://github.com/University-Help-Desk/it-helpdesk-system/commit/b55978e863f43b753133d21586bb94d26da74f8d): allowed-transition table moved from `Ticket` to `TransitionRules`; tests still green | `Ticket.changeStatus` existed as an empty method, so the test compiled and failed on its assertion (nothing was thrown), not on a compile or environment error |
