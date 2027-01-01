# Detailed Scenarios (`SC-01`..`SC-03`)

| | |
|---|---|
| Work item | #10 (BL-10) · course ID CC-16 |
| Author | Ahmet Murat Akarsu |
| Date | 2026-12-16 |
| Sources | [ELI-01](elicitation/ELI-01-interview.md) (#4), [Requirements Catalog](requirements-catalog.md) (#7), [FS-01](specifications/FS-01-ticket-transition.md) (#8), [FS-02](specifications/FS-02-deadline-overdue.md) (#8) |
| Status | Baseline scenarios – validated in [REV-01](reviews/REV-01.md) and [REV-02](reviews/REV-02.md) |

Each scenario defines concrete initial conditions, numbered normal flow, exceptions, concurrent activities
(where relevant), final state, covered requirement IDs, and the linked acceptance test (`AT-01`..`AT-03`, #39).
All timestamps use an injected `Clock` in `Europe/Istanbul` time zone; dates use January 2027 (business hours
Mon–Fri `08:30–17:30`, `2027-01-01` public holiday).

---

## SC-01 – Normal Ticket Lifecycle from Submission to Closure

- **Linked acceptance test:** `AT-01` (#39)
- **Covered requirements:** `UR-01`, `UR-02`, `UR-03`, `UR-04`, `UR-05`, `UR-07`; `SR-01`, `SR-02`, `SR-03`, `SR-04`, `SR-05`, `SR-06`, `SR-07`, `SR-08`, `SR-09`, `SR-10`, `SR-13`, `SR-15`

### Initial State
- Seeded accounts exist: `requester1` (`Requester`), `tech1` (`IT Technician`), `manager1` (`IT Manager`).
- No open ticket exists for Building B Room 204 projector.
- Injected `Clock` is fixed at **Monday, 2027-01-04 10:00:00** (within business hours `08:30–17:30`).

### Normal Flow
1. **`10:00:00` – Submit (`SR-01`–`SR-03`):** `requester1` submits a new ticket:
   - Title: `"Projector has no HDMI signal"`
   - Category: `Classroom Equipment`
   - Request type: `Incident`
   - Location: `"Building B, Room 204"`
   - Description: `"Classroom projector stays blank when lecturer connects laptop."`
   - Blocks lecture/workflow: `true`
   - System creates ticket `T-1001` with status `Open`, priority `Unset`, `submittedAt = 2027-01-04T10:00:00`, `reopenCount = 0`.
2. **`10:05:00` – Triage & Assign (`SR-04`, `SR-06`, `FS-01 T-01`):** `manager1` sets priority to `High` (1 h response / 4 h resolution → response deadline `11:00:00`, resolution deadline `14:00:00`) and assigns `T-1001` to `tech1`. Status becomes `Assigned`; audit entries record priority change and assignment.
3. **`10:15:00` – Start Work (`FS-01 T-02`, `FS-02 R-05`):** `tech1` transitions `T-1001` from `Assigned` to `In Progress`. Since `10:15:00 ≤ 11:00:00`, response SLA state becomes `Met`.
4. **`10:30:00` – Request Info / Pause (`SR-08`, `FS-01 T-03`):** `tech1` asks whether the issue occurs with a second laptop and moves `T-1001` to `Waiting for Requester`. SLA resolution clock pauses.
5. **`11:30:00` – Resume (`SR-08`, `FS-01 T-04`):** `requester1` replies `"Tested with two laptops, same blank screen."` Ticket returns to `In Progress`; 1 h of paused business time shifts resolution deadline from `14:00:00` to `15:00:00`.
6. **`13:00:00` – Resolve (`SR-07`, `FS-01 T-06`):** `tech1` replaces the faulty HDMI cable, enters resolution note `"Replaced damaged HDMI cable in lectern and verified display output"`, and marks `T-1001` as `Resolved`. Since `13:00:00 ≤ 15:00:00`, resolution SLA state becomes `Met`.
7. **`13:15:00` – Confirm & Close (`SR-10`, `FS-01 T-07`):** `requester1` confirms the fix. Ticket transitions from `Resolved` to `Closed`.

### Exceptions (What Can Go Wrong)
- **E1 (Invalid creation, Step 1):** If `requester1` submits with blank title `"   "` or missing location, system rejects with field-level validation errors (`SR-01`) and persists **0** tickets (repository count unchanged).
- **E2 (Blank resolution note, Step 6):** If `tech1` attempts `In Progress → Resolved` with an empty or whitespace-only note, system rejects with `E-03` (`SR-07`) and keeps status = `In Progress`.
- **E3 (No confirmation after `Resolved`, Step 7):** If `requester1` does not respond, the system timer automatically closes `T-1001` once 7 days elapse after `2027-01-04T13:00:00` (`SR-10`, `FS-01 T-07`).

### Concurrent Activities
- While `T-1001` progresses through Steps 1–7, `manager1` refreshes the manager dashboard (`SR-15`): `Open` / `Unassigned` increments at Step 1, `Unassigned` decrements at Step 2, and daily `Resolved` count increments at Step 6 without blocking ticket updates.

### Final State
- `T-1001` has `status = Closed`, `priority = High`, `assignee = tech1`, non-empty `resolutionNote`, `responseSla = Met`, `resolutionSla = Met`, `reopenCount = 0`.
- Audit history contains chronological entries for creation, priority set, assignment, `In Progress`, `Waiting for Requester`, `In Progress` (resumed), `Resolved`, and `Closed`, each with actor and `Clock` timestamp (`SR-09`).

---

## SC-02 – Unauthorized and Invalid Transition Failure Paths

- **Linked acceptance test:** `AT-02` (#39)
- **Covered requirements:** `UR-03`, `UR-04`, `UR-05`; `SR-04`, `SR-05`, `SR-06`, `SR-11`, `SR-12`, `SR-16`, `NFR-03`

### Initial State
- Seeded accounts exist: `requester1`, `requester2` (`Requester`), `tech1`, `tech2` (`IT Technician`), `manager1` (`IT Manager`).
- Three existing tickets:
  - `T-2001`: `status = Open`, `priority = Unset`, `assignee = null`, `requester = requester1`.
  - `T-2002`: `status = In Progress`, `priority = Medium`, `assignee = tech1`, `requester = requester1`.
  - `T-2003`: `status = Closed`, `priority = Low`, `assignee = tech1`, `requester = requester1`, `closedAt = 2027-01-04T12:00:00`, `reopenCount = 2`.
- Injected `Clock` is fixed at **Monday, 2027-01-04 14:00:00**.

### Normal Flow (Verified Rejections)
1. **Invalid transition (`E-01`, `SR-05`):** `tech1` (the assignee of `T-2002`) attempts to transition `T-2002` directly from `In Progress` to `Closed` (skipping `Resolved`). Because `tech1` is the authorized assignee, the transition is unambiguously rejected with `E-01`; `T-2002` remains `In Progress` with 0 new audit entries.
2. **Unauthorized ownership (`E-02`, `SR-05`, `SR-16`):** `tech2` (not the assignee) attempts to transition `T-2002` from `In Progress` to `Resolved` with note `"Fixed"`. System rejects with `E-02` (HTTP `403`); `T-2002` remains `In Progress` assigned to `tech1`.
3. **Unauthorized priority change (`SR-04`, `SR-16`, `NFR-03`):** `requester1` attempts to change `T-2001` priority from `Unset` to `Critical`. System rejects with HTTP `403`; `T-2001` priority remains `Unset`.
4. **Reassignment without justification (`SR-06`, #25):** `tech1` attempts to reassign `T-2002` to `tech2` with blank reason `""`. System rejects with a validation error (defined by reassignment authorization rules in `#25`, outside `FS-01` status transitions); `T-2002` remains assigned to `tech1`.
5. **Reopen limit exceeded (`E-05`, `SR-11`):** `requester1` attempts to reopen `T-2003` (already reopened 2 times, within 7 days). System rejects with `E-05` and instructs the user to open a new ticket referencing `T-2003`; `T-2003` remains `Closed` with `reopenCount = 2`.
6. **Cancel by non-owner / from `Closed` (`SR-12`, `FS-01 T-09`, `CHG-02`):** `requester2` attempts to cancel `T-2001` (owned by `requester1`), and `requester1` attempts to cancel `T-2003` (`Closed`). The domain rule rejects them with `E-02` / `E-01`; on the single-ticket web page (`/tickets/{id}`, `#34` / `CHG-02` / `NFR-03` v1.1), `requester2`'s non-owner request returns `E-06` (HTTP `404`) so ticket existence is not revealed.

### Exceptions (What Can Go Wrong)
- **E1 (Unauthenticated access):** If an unauthenticated client posts any transition request to `/tickets/T-2001/...`, the system denies access (HTTP `401` or redirect to `/login`) without invoking domain logic (`SR-16`, `NFR-03`).
- **E2 (Non-existent ticket):** If `tech1` attempts to transition `T-9999`, system returns `E-06` (`404`) without throwing an unhandled server error.

### Concurrent Activities
- Not primary here (tested in `SC-03`); all 6 rejected attempts leave the database and audit tables untouched.

### Final State
- `T-2001` is still `Open` / `Unset` / `assignee = null`.
- `T-2002` is still `In Progress` / `Medium` / `assignee = tech1`.
- `T-2003` is still `Closed` / `reopenCount = 2` (permanently locked).
- **0** unauthorized state changes and **0** stray audit entries were persisted across all 6 attempts.

---

## SC-03 – Deadline Boundary and Concurrent Overdue / Resolution Activity

- **Linked acceptance test:** `AT-03` (#39)
- **Covered requirements:** `UR-06`, `UR-07`; `SR-05`, `SR-07`, `SR-09`, `SR-13`, `SR-14`, `SR-15`, `NFR-02`, `NFR-05`

### Initial State
- Seeded accounts exist: `requester1`, `tech1`, `manager1`.
- Ticket `T-3001` (`High` priority, `campusWideOutage = false`) was submitted at **Monday, 2027-01-04 10:00:00** and assigned to `tech1` at `10:05:00` (`status = Assigned`, work not yet started).
- Per `SR-13` / `FS-02`:
  - Response target = 1 h → `responseDeadline = 2027-01-04T11:00:00` (80% warning at `10:48:00`).
  - Resolution target = 4 h → `resolutionDeadline = 2027-01-04T14:00:00` (80% warning at `13:12:00`).

### Normal Flow (Exact Boundary Checks)
1. **`10:47:59` – Before 80% threshold:** `evaluateSla(T-3001, now)` returns `responseSla = On track` (47m 59s < 48m).
2. **`10:48:00` – Exact 80% threshold (`SR-14`, `FS-02 §4`):** `evaluateSla` returns `responseSla = Warning` and surfaces an in-app warning to `tech1`.
3. **`11:00:00` – Exact response deadline (`FS-02 A-16`):** Work has still not started. At `now == responseDeadline`, `responseSla` is still **`Warning`** (NOT `Overdue`; overdue is strictly after the deadline). Manager dashboard overdue count = `0`.
4. **`11:00:01` – One second past deadline (`SR-14` v1.1, `CHG-01` #115 / #32, `FS-02 §4`):** `evaluateSla` transitions `responseSla` to **`Overdue`**. `T-3001` is highlighted in red on `manager1`'s dashboard (`overdueCount = 1`). Per `CHG-01` (`SR-14` v1.1), `SYSTEM` automatically escalates `T-3001` once from `High` to **`Critical`** (recording a `SYSTEM` audit entry; `campusWideOutage` stays `false` per `CF-01` safeguard; `assignee` remains `tech1`).
5. **`11:10:00` – Late response (`FS-02 R-05`, `R-07`):** `tech1` starts work (`Assigned → In Progress`). Response SLA is finalized as **`Breached`** (no longer actively `Overdue`). Because step 4 escalated `T-3001` to `Critical` (with `campusWideOutage = false`), `FS-02 R-07` recalculates the unmet resolution deadline from `10:00:00` with the 2 h target → `resolutionDeadline = 12:00:00` (`On track` until `11:36:00` `Warning`, then `Overdue` after `12:00:00`; no second automatic escalation occurs).

### Concurrent Activities (`NFR-02`, `FS-01` Concurrent Transition, `ADR-003`)
6. **`14:00:01` – Concurrent Duplicate Resolve (Write–Write Conflict):**
   - **Thread A (`tech1`):** Submits `In Progress → Resolved` on `T-3001` (at `@Version = v`) with resolution note `"Cleared print spooler and restarted service"` at `14:00:01`.
   - **Thread B (`tech1` duplicate click / parallel request):** Submits `In Progress → Resolved` on `T-3001` (with the same stale `@Version = v`) at the exact same timestamp `14:00:01`.
   - **Expected concurrency outcome (`NFR-02`, `ADR-003`):**
     - Optimistic locking (`@Version`) ensures **exactly 1** transition commits (`version = v + 1`), and the second concurrent request is rejected with `E-01` (stale version conflict) with zero corrupt state or duplicate audit entries.
     - Because `14:00:01 > 12:00:00` (the recalculated `Critical` resolution deadline), the committed resolution records `status = Resolved` and `resolutionSla = Breached` (late by 2 hours and 1 second). Subsequent SLA/dashboard evaluation (read-only per `FS-02`) no longer counts `T-3001` as actively `Overdue` (`overdueCount = 0`, daily `Resolved` count incremented by 1).

### Exceptions (What Can Go Wrong)
- **E1 (After-hours / holiday submission):** If a `Medium` ticket is submitted on **Thursday, 2026-12-31 16:00:00** (with `2027-01-01` as a public holiday and Jan 2–3 weekend), the response deadline rolls over to **Monday, 2027-01-04 11:00:00** (1.5 h Thu + 2.5 h Mon).
- **E2 (Critical campus-wide outage 24/7):** If a `Critical` ticket with `campusWideOutage = true` is submitted on **Saturday, 2027-01-09 03:00:00**, the clock runs 24/7 → `responseDeadline = 03:15:00`, `resolutionDeadline = 05:00:00`.
- **E3 (Clock before submission):** If `evaluateSla` is invoked with `now < submittedAt`, system returns `E-10` without modifying state.

### Final State
- `T-3001` has `status = Resolved`, `priority = Critical` (auto-escalated once from `High` at `11:00:01` per `CHG-01` / `SR-14` v1.1, with `campusWideOutage = false`), `responseSla = Breached`, `resolutionSla = Breached`, non-empty `resolutionNote`, and a consistent audit trail with **0** duplicate or corrupt transitions.
- Manager dashboard shows `overdueCount = 0` for `T-3001` and includes `T-3001` in daily `Resolved` count.
