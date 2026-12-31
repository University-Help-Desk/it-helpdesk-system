# Use Case Diagram and Domain Class Diagram

| | |
|---|---|
| Work item | #16 (BL-16) |
| Author | Rıdvan Şevki Karslı |
| Status | v1.0 – based on ELI-01 candidates C-01 … C-14, FS-01 and the change CHG-01; compared with the code of release v1.0.1 on 2026-12-31 |

## 1. Use case diagram

Mermaid has no UML use case notation, so actors and use cases are drawn as a flowchart; the box is the system boundary.

```mermaid
flowchart LR
    REQ([Requester])
    TEC([IT Technician])
    MAN([IT Manager])
    TMR([Timer - system clock])

    subgraph SYS[IT Help Desk system]
        UC1((Submit ticket))
        UC2((View own tickets))
        UC3((Reply to question))
        UC4((Confirm resolution))
        UC5((Reopen ticket))
        UC6((Cancel ticket))
        UC7((View ticket queue))
        UC8((Assign or self-assign ticket))
        UC9((Update status / resolve ticket))
        UC10((Set or change priority))
        UC11((Reassign ticket))
        UC12((View manager dashboard))
        UC13((Auto-close tickets))
        UC14((Flag SLA warning and overdue))
        UC15((Escalate overdue ticket))
    end

    REQ --- UC1
    REQ --- UC2
    REQ --- UC3
    REQ --- UC4
    REQ --- UC5
    REQ --- UC6
    TEC --- UC7
    TEC --- UC8
    TEC --- UC9
    TEC --- UC10
    TEC --- UC11
    MAN --- UC7
    MAN --- UC8
    MAN --- UC10
    MAN --- UC11
    MAN --- UC5
    MAN --- UC12
    TMR --- UC13
    TMR --- UC14
    TMR --- UC15
```

| Use case | Actor | Source |
|---|---|---|
| Submit ticket | Requester | ELI-01 C-01, C-02, C-03, C-04 |
| Reply, confirm, reopen, cancel | Requester | C-09, C-10, C-11 |
| Reopen (exceptional) | IT Manager | C-10 |
| Assign, self-assign, reassign | IT Technician, IT Manager | C-06 |
| Update status, resolve | IT Technician | C-07, C-08 |
| Set / change priority | IT Technician, IT Manager | C-05 |
| View dashboard | IT Manager | C-14 |
| Auto-close, SLA warning, overdue | Timer | C-12, C-13 |
| Escalate overdue ticket (one level, once per ticket) | Timer | SR-14 v1.1 (CHG-01) |

UC14 is a rule of the domain layer. The pages show only the number of overdue tickets on the manager dashboard, not the
state of a single ticket ([known limitations](../../operations/known-limitations.md)).

The diagram shows who has which goal; the exact permission rules are in FS-01 and the authorization requirements (#25).

## 2. Domain class diagram

Only domain concepts; no framework classes.

```mermaid
classDiagram
    class Ticket {
        id
        title
        description
        location
        requestType
        category
        priority
        campusWideOutage
        status
        createdAt
        statusChangedAt
        resolvedAt
        reopenCount
        resolutionNote
        cancellationReason
        version
    }
    class User {
        id
        name
        role
    }
    class AuditEntry {
        timestamp
        action
        fromStatus
        toStatus
        oldValue
        newValue
        note
    }
    class SlaPolicy {
        priority
        responseTarget
        resolutionTarget
    }
    class Clock {
        <<java.time>>
        instant()
    }
    class Status {
        <<enumeration>>
        OPEN
        ASSIGNED
        IN_PROGRESS
        WAITING_FOR_REQUESTER
        RESOLVED
        CLOSED
        CANCELLED
    }
    class Priority {
        <<enumeration>>
        UNSET
        LOW
        MEDIUM
        HIGH
        CRITICAL
    }
    class Role {
        <<enumeration>>
        REQUESTER
        TECHNICIAN
        MANAGER
    }

    User "1" <-- "0..*" Ticket : requester
    User "0..1" <-- "0..*" Ticket : assignee
    Ticket "1" *-- "0..*" AuditEntry : history
    AuditEntry "0..*" --> "0..1" User : actor (none for the system timer)
    SlaPolicy "1" <-- "0..*" Ticket : priority decides targets
    Ticket --> Status
    Ticket --> Priority
    User --> Role
```

Decisions shown in the diagram:

- **Status, Priority and Role are enumerations** because the interview fixed their values (ELI-01 F-04, F-09; FS-01).
- **Time comes from `java.time.Clock`** (ADR-002), so deadline, 3-day, 7-day and reopen-window rules can be tested with `Clock.fixed()` (ELI-01 AS-04). The application layer reads the clock once per use case and passes the time to the rules, so `Ticket` itself does not depend on `Clock`.
- **`version`** is the counter for optimistic locking (ADR-003). In the code it is stored in `TicketEntity` and passed with `TicketRef`, not in the domain class `Ticket`.
- **`SlaPolicy`** is a concept: the code has the targets per priority in `SlaRules`.
- **Core domain only:** application classes such as `TicketService` are not drawn; they are described in the architecture description (#15).
- **AuditEntry belongs to Ticket** (composition): every assignment and status change is stored with actor and time (ELI-01 C-11 / FS-01).
- **`reopenCount`** lives on the ticket, because the limit of 2 is a property of one ticket.
- **Category and request type** are plain values for now; if the client wants them configurable they become classes.

## 3. Consistency with other artifacts

| Artifact | Check |
|---|---|
| FS-01 / state diagram (#18) | Status names are identical |
| ELI-01 candidates | Each use case traces to a candidate (section 1) |
| Open points | Priority is `UNSET` at creation (ELI-01 F-05); category list is fixed to five values (F-01) |
