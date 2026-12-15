# ADR-002: Time comes from an injectable Clock
Date: 2026-12-12 · Status: Proposed

## Context
Several rules depend on time: response and resolution deadlines, the 80 % warning, the 3-business-day
auto-close, the 7-day auto-close and the 7-day reopen window (ELI-01 F-06 … F-10). Tests must check "just
before", "exactly at" and "just after" a deadline, be repeatable, and never wait in real time (assignment §4).

## Options considered
1. **Call `Instant.now()` directly in the rules.** Simple, but boundary tests are impossible without waiting or changing the machine's time.
2. **Inject a `Clock` interface** (domain port) into the code that needs the time. Production uses the system clock; tests use a fixed or movable clock.
3. **Pass the current time as a method parameter everywhere.** Testable, but every method signature and call site changes, and callers could pass inconsistent times within one use case.

## Decision
Option 2. The domain defines a `Clock` interface with `now()`. `TicketService` reads it once per use case
and gives the value to the rules, so one operation uses one consistent time. Direct calls to `now()` in
domain and application code are not allowed.

## Consequences and trade-offs
- (+) Deterministic boundary tests for deadlines, auto-close and reopen windows.
- (+) One timestamp per operation, used for `statusChangedAt`, the audit entry and the guards.
- (−) A small extra type and wiring in the Spring configuration.
- (−) Scheduled jobs (auto-close) still need a trigger; the trigger calls a use case that uses the `Clock`, so the rule stays testable.

## Related requirements
ELI-01 AS-04, F-06 … F-10; FS-01 boundary cases; assignment §4 (controllable clock).
