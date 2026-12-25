# State Diagram – Ticket Lifecycle

| | |
|---|---|
| Work item | #18 (BL-18) |
| Author | Rıdvan Şevki Karslı |
| Status | Draft v0.1 – must match FS-01 (#8, PR #76); assumptions A-01 … A-05 are not yet confirmed by the client |

## Diagram

```mermaid
stateDiagram-v2
    [*] --> Open : create ticket [title, category, type, location, description valid]

    Open --> Assigned : T-01 assign [Manager, or Technician self-assigns unassigned ticket]
    Assigned --> InProgress : T-02 start work [actor is assignee]
    InProgress --> WaitingForRequester : T-03 ask requester [actor is assignee] / pause SLA clock
    WaitingForRequester --> InProgress : T-04 requester replies, or assignee resumes / resume SLA clock
    WaitingForRequester --> Closed : T-05 no reply for 3 business days [system timer, A-01]
    InProgress --> Resolved : T-06 resolve [assignee, resolution note not blank]
    Resolved --> Closed : T-07 requester confirms, or 7 days pass [A-02]
    Resolved --> Assigned : T-08 reopen [before closure, reopen count < 2, A-04]
    Closed --> Assigned : T-08 reopen [within 7 calendar days of Closed through 23:59 Europe/Istanbul, reopen count < 2, A-02, A-03, A-04]

    Open --> Cancelled : T-09 cancel [requester, reason not blank]
    Assigned --> Cancelled : T-09 cancel [requester, reason not blank]
    InProgress --> Cancelled : T-09 cancel [requester, reason not blank]
    WaitingForRequester --> Cancelled : T-09 cancel [requester, reason not blank]

    Closed --> [*] : reopen window passed or reopen limit reached
    Cancelled --> [*]
```

## Notes

- State names and transition IDs (T-01 … T-09) are the same as in FS-01; guards are shortened here, the full rule is in FS-01.
- `Closed` is final after the reopen window (7 calendar days from `Closed`, through `23:59 Europe/Istanbul` on day 7) has passed or the reopen limit (2) is reached; a new ticket referencing the old ID is then required.
- `Cancelled` has no outgoing transition.
- Any transition not shown is invalid: it is rejected and the ticket stays unchanged (FS-01, E-01).
- Reassignment (Assigned → Assigned) is not a status change and is therefore not drawn.
- Not drawn because the interview did not define them: escalation (no automatic status or priority change, ELI-01 F-13) and overdue (a flag on the ticket, not a state).

## Open points

| ID | Point | Shown as |
|---|---|---|
| A-01 | Auto-close of a waiting ticket ends in `Closed`, not `Cancelled` | T-05 |
| A-02, A-03 | 7 days = calendar days; reopen window starts at `Closed` and is inclusive through `23:59 Europe/Istanbul` on day 7 (confirmed in `REV-01-01`, `REV-01-02`) | T-07, T-08 |
| A-04 | A reopened ticket returns to `Assigned` | T-08 |
| A-06 | A ticket closed automatically by T-05 can still be reopened within 7 days; not confirmed by the client, may change the T-05 / T-08 arrows | T-05, T-08 |
