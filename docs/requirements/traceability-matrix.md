# Requirements Traceability Matrix

Chain: elicitation/feedback → UR → SR/NFR → specification → issue → PR → tests → CI run → release.

| Req ID | Version | Source | Parent UR | Spec (FS/DT/SC) | Issue(s) | PR(s) | Unit / TDD tests | Integration tests | Acceptance tests | Last CI run | Release | Status |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| SR-04 | 1.0 | ELI-01 F-04, F-05; ELI-02 F-05; DEC-013 | UR-02 | DT-01 R7–R9; FS-02 R-06, R-07 | #24 | #113 | `TicketPriorityAndClassificationTest` | – | – | – | – | Domain rule implemented; no service or page uses it yet |
| SR-05 | 1.0 | ELI-01 F-08..F-11; ELI-02 F-09 | UR-04, UR-05 | FS-01 | #27 | #86, #105, #109 | TDD-03; `TicketLifecycleTest`, `TransitionTableTest`, `TicketOwnershipTest` | – | AT-02 (planned, #39) | – | – | Domain rules implemented; no service or page uses them yet |
| SR-07 | 1.0 | ELI-01 F-14; REV-01-10 | UR-04 | FS-01 T-06 | #28 | #121 | `TicketResolutionTest` | – | – | – | – | Domain rule implemented; no service or page uses it yet |
| SR-10 | 1.0 | ELI-01 F-09; REV-01-01 | UR-05 | FS-01 T-07 | #28 | #121 | `TicketResolutionTest` | – | – | – | – | Domain rule implemented; no service or page uses it yet |
| SR-12 | 1.0 | ELI-01 F-11; REV-01-08 | UR-05 | FS-01 T-09 | #28 | #121 | `TicketResolutionTest` | – | – | – | – | Domain rule implemented; no service or page uses it yet |
| SR-09 | 1.0 | ELI-02 F-05, F-13, C-11 | UR-01 | FS-01 (outputs); DT-01 R10, R11, R13 | #30 | #123 | `TicketHistoryTest`, `TicketCreationServiceTest` | `TicketAuditIntegrationTests` | – | – | – | Domain rule and storage implemented; only ticket creation stores history so far |
