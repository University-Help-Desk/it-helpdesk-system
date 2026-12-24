# Requirements Traceability Matrix

Chain: elicitation/feedback → UR → SR/NFR → specification → issue → PR → tests → CI run → release.

| Req ID | Version | Source | Parent UR | Spec (FS/DT/SC) | Issue(s) | PR(s) | Unit / TDD tests | Integration tests | Acceptance tests | Last CI run | Release | Status |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| SR-05 | 1.0 | ELI-01 F-08..F-11; ELI-02 F-09 | UR-04, UR-05 | FS-01 | #27 | #86, #105, #109 | TDD-03; `TicketLifecycleTest`, `TransitionTableTest`, `TicketOwnershipTest` | – | AT-02 (planned, #39) | – | – | Domain rules implemented; no service or page uses them yet |
