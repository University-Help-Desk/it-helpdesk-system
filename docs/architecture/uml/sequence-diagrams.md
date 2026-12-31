# Sequence Diagrams

| | |
|---|---|
| Work item | #17 (BL-17) |
| Author | Rıdvan Şevki Karslı |
| Status | v1.0 – matches FS-01, the state diagram and the architecture description; compared with the code of release v1.0.1 on 2026-12-31 |

## SD-1 – Submit a ticket (normal flow)

Requester submits a valid ticket. The ticket is created in `Open` with priority `Unset` (ELI-01 C-02, C-04).

```mermaid
sequenceDiagram
    actor R as Requester
    participant W as Web (Thymeleaf)
    participant S as TicketCreationService
    participant C as java.time.Clock
    participant D as Ticket (domain)
    participant P as TicketRepository

    R->>W: submit form (title, category, type, location, description)
    W->>W: check input format
    W->>S: createTicketFor(data, current user)
    S->>C: instant()
    C-->>S: time
    S->>D: create(data, time), submitFor(requester)
    Note over D: all mandatory fields present and not blank,<br/>status = OPEN, priority = UNSET
    D-->>S: ticket
    S->>P: save(ticket + audit entry)
    P-->>S: saved
    S-->>W: ticket
    W-->>R: confirmation page with ticket id
```

Rules shown: mandatory fields are checked in the domain (ADR-001); one time value is read once (ADR-002); ticket and audit entry are saved together.

## SD-2 – Change status: failure paths

A user tries to change the status of a ticket, for example a technician resolving it (FS-01, T-06). It shows the failure outcomes (ticket not found, a stale version before and during saving, E-01, E-02, E-03) and the success outcome.

```mermaid
sequenceDiagram
    actor U as User (e.g. IT Technician)
    participant W as Web
    participant S as TicketService
    participant P as TicketRepository
    participant C as java.time.Clock
    participant D as Ticket (domain)

    U->>W: resolve ticket 42 with note
    W->>S: resolve(ticket 42 with the version on the page, note, actor)
    S->>P: findById(42)
    alt ticket not found
        P-->>S: nothing
        S-->>W: error E-06
        W-->>U: "ticket not found"
    else stored version is not the version on the page
        P-->>S: ticket
        S-->>W: error E-01, nothing saved
        W-->>U: "ticket changed, reload and try again"
    else ticket found, same version v
        P-->>S: ticket
        S->>C: instant()
        C-->>S: time
        S->>D: resolve(note, actor, time)
        alt transition not allowed from current status
            D-->>S: rejected E-01
            S-->>W: error, nothing saved
            W-->>U: "this change is not allowed"
        else actor is not the assignee or role not allowed
            D-->>S: rejected E-02
            S-->>W: error, nothing saved
            W-->>U: "you may not do this"
        else resolution note blank
            D-->>S: rejected E-03
            S-->>W: error, nothing saved
            W-->>U: "resolution note is required"
        else all guards hold
            D-->>S: ticket now RESOLVED
            S->>P: save(ticket, audit entry) with version v
            alt another change was saved first (stale version)
                P-->>S: conflict
                S-->>W: error E-01, nothing saved
                W-->>U: "ticket changed, reload and try again"
            else saved
                P-->>S: ok
                S-->>W: success
                W-->>U: updated ticket page
            end
        end
    end
```

Rules shown: error codes E-01, E-02, E-03, E-06 as in FS-01; on every failure the ticket and the audit history stay unchanged; the stale-version case follows ADR-003 (optimistic locking).

## Consistency

| Diagram | Matches |
|---|---|
| SD-1 | ELI-01 C-02, C-04; use case "Submit ticket" (#16); component names in the architecture description (#15) |
| SD-2 | FS-01 T-06 and error codes; state diagram (#18); ADR-001 (rules in domain), ADR-002 (java.time.Clock), ADR-003 (stale version) |
