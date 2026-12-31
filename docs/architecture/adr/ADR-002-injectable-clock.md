# ADR-002: Time comes from an injected java.time.Clock
Date: 2026-12-12 · Status: Accepted (reviewed in PR #82, merged 2026-12-16; compared with the code of v1.0.1 on 2026-12-31)

## Context
Several rules depend on time: response and resolution deadlines, the 80 % warning, the 3-business-day
auto-close, the 7-day auto-close and the 7-day reopen window (ELI-01 F-06 … F-10). Tests must check "just
before", "exactly at" and "just after" a deadline, be repeatable, and never wait in real time (assignment §4).

## Options considered
1. **Call `Instant.now()` directly in the rules.** Simple, but boundary tests are impossible without waiting or changing the machine's time.
2. **Inject a `java.time.Clock`** into the code that needs the time. Production uses `Clock.systemUTC()`; tests use `Clock.fixed()` or `Clock.offset()`.
3. **Pass the current time as a method parameter everywhere.** Testable, but every method signature and call site changes, and callers could pass inconsistent times within one use case.

## Decision
Option 2, using the standard `java.time.Clock`. An own `Clock` interface was rejected in the review of #82
because it would clash with the JDK type and add nothing: `Clock.fixed()` and `Clock.offset()` already cover
the boundary tests. `TicketService` calls `clock.instant()` once per use case and gives the value to the rules,
so one operation uses one consistent time. Direct calls to `Instant.now()` and `LocalDateTime.now()` in
domain and application code are not allowed.

## Consequences and trade-offs
- (+) Deterministic boundary tests for deadlines, auto-close and reopen windows.
- (+) One timestamp per operation, used for `statusChangedAt`, the audit entry and the guards.
- (−) A `Clock` bean in the Spring configuration and one more constructor parameter.
- (−) Scheduled jobs (auto-close) still need a trigger; the trigger calls a use case that uses the `Clock`, so the rule stays testable.

## Related requirements
ELI-01 AS-04, F-06 … F-10; FS-01 boundary cases; assignment §4 (controllable clock).
