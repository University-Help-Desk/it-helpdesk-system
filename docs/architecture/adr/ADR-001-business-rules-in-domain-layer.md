# ADR-001: Business rules live in a framework-free domain layer
Date: 2026-12-12 · Status: Accepted (reviewed in PR #82, merged 2026-12-16; compared with the code of v1.0.1 on 2026-12-31)

## Context
The core of the product is a set of rules: permitted status transitions and who may do them, reopen limits,
mandatory notes, deadlines (FS-01, ELI-01). The course requires these rules to be developed test-first in
small Red–Green–Refactor cycles, and the team must produce a failing test output for each cycle. Spring and
a database slow these cycles down and make failures harder to read.

## Options considered
1. **Rules in the controllers or services of the Spring application.** Fast to write, but a test needs the
   Spring context and often a database; rules get mixed with HTTP and storage code.
2. **Rules in a plain Java domain layer** (`domain` package), called by `TicketService`. Tests are plain JUnit tests that run in milliseconds.
3. **Rules in database constraints and triggers.** Hard to test, hard to read for a team new to the stack, and moves logic away from the code under review.

## Decision
Option 2. The `domain` package contains `Ticket`, the status and priority types and the transition rules. It
has no dependency on Spring, JPA or the web layer. `TicketService` only loads data, calls the domain, and
saves the result.

## Consequences and trade-offs
- (+) Red–Green–Refactor cycles run in milliseconds and fail for the right reason.
- (+) Each member can own a rule and test it without the rest of the system.
- (−) Extra mapping code between domain objects and database tables.
- (−) The team must keep rules out of controllers during review; the PR checklist should ask for it.

## Related requirements
FS-01 (transitions), ELI-01 C-05 … C-12, test strategy (#37), TDD-01 … TDD-05.
