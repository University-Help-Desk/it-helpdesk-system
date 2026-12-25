# Requirements Traceability Matrix

Chain: elicitation/feedback → UR → SR/NFR → specification → issue → PR → tests → CI run → release.

| Req ID | Version | Source | Parent UR | Spec (FS/DT/SC) | Issue(s) | PR(s) | Unit / TDD tests | Integration tests | Acceptance tests | Last CI run | Release | Status |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| SR-04 | 1.0 | ELI-01 F-04, F-05; ELI-02 F-05; DEC-013 | UR-02 | DT-01 R7–R9; FS-02 R-06, R-07 | #24 | #113 | `TicketPriorityAndClassificationTest` | – | – | – | – | Domain rule implemented; no service or page uses it yet |
| SR-05 | 1.0 | ELI-01 F-08..F-11; ELI-02 F-09 | UR-04, UR-05 | FS-01 | #27 | #86, #105, #109 | TDD-03; `TicketLifecycleTest`, `TransitionTableTest`, `TicketOwnershipTest` | – | AT-02 (planned, #39) | – | – | Domain rules implemented; no service or page uses them yet |
