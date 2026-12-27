# Requirements Traceability Matrix

Chain: elicitation/feedback → UR → SR/NFR → specification → issue → PR → tests → CI run → release.

| Req ID | Version | Source | Parent UR | Spec (FS/DT/SC) | Issue(s) | PR(s) | Unit / TDD tests | Integration tests | Acceptance tests | Last CI run | Release | Status |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| SR-04 | 1.0 | ELI-01 F-04, F-05; ELI-02 F-05; DEC-013 | UR-02 | DT-01 R7–R9; FS-02 R-06, R-07 | #24, #126 | #113, #127 | `TicketPriorityAndClassificationTest` | `TicketServiceIntegrationTests` | – | – | – | Domain rule and service implemented; no page uses it yet |
| SR-05 | 1.0 | ELI-01 F-08..F-11; ELI-02 F-09 | UR-04, UR-05 | FS-01 | #27, #126 | #86, #105, #109, #127 | TDD-03; `TicketLifecycleTest`, `TransitionTableTest`, `TicketOwnershipTest` | IT-03: `TicketServiceIntegrationTests` | AT-02 (planned, #39) | – | – | Domain rule and service implemented; no page uses it yet |
| SR-07 | 1.0 | ELI-01 F-14; REV-01-10 | UR-04 | FS-01 T-06 | #28, #126 | #121, #127 | `TicketResolutionTest` | `TicketServiceIntegrationTests` | – | – | – | Domain rule and service implemented; no page uses it yet |
| SR-08 | 1.0 | ELI-01 F-08; ELI-02 F-08; REV-01-03 | UR-04 | FS-01 T-03–T-05; FS-02 R-04; DT-01 R2, R7 | #122 | #137 | TDD-04d; `SlaPauseTest` | IT-04: `DashboardServiceIT04Tests` | – | – | – | Pause implemented; the automatic closing after 3 business days (T-05) is not implemented |
| SR-10 | 1.0 | ELI-01 F-09; REV-01-01 | UR-05 | FS-01 T-07 | #28 | #121 | `TicketResolutionTest` | – | – | – | – | Domain rule implemented; no service or page uses it yet |
| SR-12 | 1.0 | ELI-01 F-11; REV-01-08 | UR-05 | FS-01 T-09 | #28, #126 | #121, #127 | `TicketResolutionTest` | `TicketServiceIntegrationTests` | – | – | – | Domain rule and service implemented; no page uses it yet |
| SR-09 | 1.0 | ELI-02 F-05, F-13, C-11 | UR-01 | FS-01 (outputs); DT-01 R10, R11, R13 | #30, #126 | #123, #127 | `TicketHistoryTest`, `TicketCreationServiceTest` | `TicketAuditIntegrationTests`, `TicketServiceIntegrationTests` | – | – | – | Domain rule and service implemented; no page uses it yet |
| SR-13 | 1.0 | ELI-01 F-06, F-07; ELI-02 F-06, F-07; DEC-014 | UR-06 | FS-02 R-01–R-04, R-06–R-09 | #31, #122 | #120, #137 | TDD-04b, TDD-04d; `BusinessTimeDeadlineTest`, `SlaStateTest`, `SlaPauseTest` | IT-04: `DashboardServiceIT04Tests` | AT-03 (planned, #39) | – | – | Domain rule implemented, with pause and reopen; the dashboard counts use it |
| SR-14 | 1.1 | ELI-01 F-13; ELI-02 F-17; CHG-01 (#115, CF-01) | UR-06 | FS-02 §4; DT-01 v1.1 R1, R3–R6 | #31, #115, #32 | #120, #117, #128 | TDD-04, TDD-04c; `ResponseDeadlineTest`, `SlaStateTest`, `TicketEscalationTest` | – | AT-03 (planned, #39) | – | – | Domain rule v1.1 (CHG-01 priority-based escalation) implemented; no service or page uses it yet |
| SR-15 | 1.0 | ELI-01 F-15; REV-01-11 | UR-07 | FS-02 §4 (overdue); SC-01, SC-03 | #33, #122 | #129, #137 | `DashboardCountsTest` | IT-04: `DashboardServiceIT04Tests` | – | – | – | Counts and role check implemented; the counts respect pause and reopen (#122); the page follows in #36 |
| SR-11 | 1.0 | ELI-01 F-10; REV-01-01, REV-01-02 | UR-05 | FS-01 T-08 | #29 | #134 | TDD-05; `TicketReopenTest` | `TicketServiceIntegrationTests` | – | – | – | Domain rule and service implemented; no page uses it yet |
