package edu.university.helpdesk.domain;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class Ticket {

    public static final String REMOTE_LOCATION = "Remote / Online";
    public static final String AUTO_ESCALATION_NOTE = "Escalated automatically by system on SLA breach";
    public static final String AUTO_CLOSE_NO_RESPONSE_NOTE =
            "Closed automatically after 3 business days without requester response";

    /** SR-10: 7 calendar days. Turkey has no clock changes, so this equals 7 x 24 hours. */
    private static final Duration CONFIRMATION_PERIOD = Duration.ofDays(7);

    /** SR-08 (FS-01 T-05): 3 business days = 27 business hours (9 h/day, FS-02 A-07). */
    private static final Duration NO_RESPONSE_PERIOD = Duration.ofHours(27);

    private UUID id;
    private String title;
    private String description;
    private Category category;
    private RequestType requestType;
    private String location;
    private boolean blocksWorkflow;
    private Priority priority = Priority.UNSET;
    private boolean campusWideOutage;
    private UUID campusWideOutageSetById;
    private Instant campusWideOutageSetAt;
    private UUID prioritySetById;
    private Instant prioritySetAt;
    private Status status = Status.OPEN;
    private Instant createdAt;
    private Instant statusChangedAt;
    private int reopenCount;
    private Instant resolvedAt;
    private String resolutionNote;
    private String cancellationReason;
    private UUID requesterId;
    private UUID assigneeId;
    private UUID assignedById;
    private Instant assignedAt;
    private String assignmentReason;
    private final List<AuditEntry> history = new ArrayList<>();

    public static Ticket open() {
        return new Ticket();
    }

    /**
     * Creates a validated new ticket (SR-01, SR-02, SR-03).
     * Creation timestamp must come from an injected {@link java.time.Clock} (ADR-002).
     */
    public static Ticket create(
            String title,
            String description,
            Category category,
            RequestType requestType,
            String location,
            boolean blocksWorkflow,
            Instant createdAt) {
        String validTitle = requireNonBlank(title, "title");
        String validDescription = requireNonBlank(description, "description");
        if (category == null) {
            throw new InvalidTicketException("category", "category must not be null");
        }
        if (requestType == null) {
            throw new InvalidTicketException("requestType", "requestType must not be null");
        }
        String validLocation = resolveLocation(category, location);
        if (createdAt == null) {
            throw new InvalidTicketException("createdAt", "createdAt must not be null");
        }

        Ticket ticket = new Ticket();
        ticket.id = UUID.randomUUID();
        ticket.title = validTitle;
        ticket.description = validDescription;
        ticket.category = category;
        ticket.requestType = requestType;
        ticket.location = validLocation;
        ticket.blocksWorkflow = blocksWorkflow;
        ticket.priority = Priority.UNSET;
        ticket.status = Status.OPEN;
        ticket.createdAt = createdAt;
        ticket.statusChangedAt = createdAt;
        ticket.reopenCount = 0;
        return ticket;
    }

    /** Creates a validated new ticket that belongs to the given requester (FS-01: "own ticket"). */
    public static Ticket create(
            String title,
            String description,
            Category category,
            RequestType requestType,
            String location,
            boolean blocksWorkflow,
            Instant createdAt,
            UUID requesterId) {
        Ticket ticket = create(title, description, category, requestType, location, blocksWorkflow, createdAt);
        ticket.submitFor(requesterId);
        return ticket;
    }

    /** Links a new ticket to its requester and starts its history (SR-09). Possible only once. */
    public void submitFor(UUID newRequesterId) {
        if (newRequesterId == null) {
            throw new InvalidTicketException("requesterId", "requesterId must not be null");
        }
        if (requesterId != null) {
            throw new InvalidTicketException("requesterId", "the ticket already has a requester");
        }
        requesterId = newRequesterId;
        record(createdAt, AuditAction.CREATED, newRequesterId, null, null, null, null);
    }

    /**
     * Restores a stored ticket (#126). Adds no history entry and checks no rules, because the ticket was
     * valid when it was saved. Who assigned the ticket or set the priority, and when, is only in the history.
     */
    public static Ticket restore(TicketState state, List<AuditEntry> history) {
        Ticket ticket = new Ticket();
        ticket.id = state.id();
        ticket.title = state.title();
        ticket.description = state.description();
        ticket.category = state.category();
        ticket.requestType = state.requestType();
        ticket.location = state.location();
        ticket.blocksWorkflow = state.blocksWorkflow();
        ticket.priority = state.priority();
        ticket.campusWideOutage = state.campusWideOutage();
        ticket.status = state.status();
        ticket.requesterId = state.requesterId();
        ticket.assigneeId = state.assigneeId();
        ticket.createdAt = state.createdAt();
        ticket.statusChangedAt = state.statusChangedAt();
        ticket.resolvedAt = state.resolvedAt();
        ticket.reopenCount = state.reopenCount();
        ticket.resolutionNote = state.resolutionNote();
        ticket.cancellationReason = state.cancellationReason();
        ticket.history.addAll(history);
        return ticket;
    }

    private static String resolveLocation(Category category, String location) {
        if (category == Category.ACCOUNT_PASSWORD && (location == null || location.isBlank())) {
            return REMOTE_LOCATION;
        }
        return requireNonBlank(location, "location");
    }

    private static String requireNonBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new InvalidTicketException(field, field + " must not be blank");
        }
        return value.trim();
    }

    /** History of the ticket, oldest entry first (SR-09). */
    public List<AuditEntry> getHistory() {
        return List.copyOf(history);
    }

    /** Time of the first start of work (FS-01 T-02), which ends the response time, or null if work has not started. */
    public Instant getWorkStartedAt() {
        return history.stream()
                .filter(e -> e.fromStatus() == Status.ASSIGNED && e.toStatus() == Status.IN_PROGRESS)
                .map(AuditEntry::occurredAt)
                .findFirst()
                .orElse(null);
    }

    private void record(Instant at, AuditAction action, UUID actorId, Status from, Object oldValue, Object newValue,
            String note) {
        history.add(new AuditEntry(at, action, actorId, from, status, text(oldValue), text(newValue), note));
    }

    private static String text(Object value) {
        return value == null ? null : value.toString();
    }

    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public RequestType getRequestType() {
        return requestType;
    }

    public String getLocation() {
        return location;
    }

    public boolean isBlocksWorkflow() {
        return blocksWorkflow;
    }

    public Priority getPriority() {
        return priority;
    }

    public boolean isCampusWideOutage() {
        return campusWideOutage;
    }

    public UUID getCampusWideOutageSetById() {
        return campusWideOutageSetById;
    }

    public Instant getCampusWideOutageSetAt() {
        return campusWideOutageSetAt;
    }

    public UUID getPrioritySetById() {
        return prioritySetById;
    }

    public Instant getPrioritySetAt() {
        return prioritySetAt;
    }

    public boolean isAutoEscalated() {
        return history.stream()
                .anyMatch(entry -> entry.action() == AuditAction.PRIORITY_CHANGED && entry.isBySystem());
    }

    /**
     * Evaluates priority-based automatic escalation on SLA breach (CHG-01 #115, SR-14 v1.1, DT-01 R6 v1.1, #32).
     * Running tickets ({@code OPEN}, {@code ASSIGNED}, {@code IN_PROGRESS}) that are overdue on response or
     * resolution SLA escalate by one priority level ({@code LOW -> MEDIUM -> HIGH -> CRITICAL}), at most once
     * per ticket (derived from history so it survives {@link #restore}). Recalculated deadlines under FS-02 R-07
     * do not trigger a second automatic escalation. Escalating {@code HIGH -> CRITICAL} keeps
     * {@code campusWideOutage = false} (client safeguard, CF-01).
     * Paused ({@code WAITING_FOR_REQUESTER}) and finished ({@code RESOLVED}, {@code CLOSED}, {@code CANCELLED})
     * tickets never escalate.
     *
     * @param now current time from an injected {@link java.time.Clock} (ADR-002)
     * @param calendar business calendar used for SLA evaluation
     * @return {@code true} if priority was escalated; {@code false} otherwise
     */
    public boolean escalateIfOverdue(Instant now, BusinessCalendar calendar) {
        if (now == null) {
            throw new InvalidTicketException("now", "now must not be null");
        }
        if (calendar == null) {
            throw new InvalidTicketException("calendar", "calendar must not be null");
        }
        if (createdAt == null) {
            throw new InvalidTicketException("createdAt", "createdAt must not be null");
        }
        if (!EscalationRules.isRunning(status) || isAutoEscalated()) {
            return false;
        }
        Instant respondedAt = getWorkStartedAt();
        SlaState response = SlaRules.responseState(priority, campusWideOutage, createdAt, respondedAt, now, calendar);
        // Running means not resolved: after a reopen, resolvedAt still holds the previous resolution (FS-02 R-09).
        SlaState resolution = SlaRules.resolutionState(priority, campusWideOutage, createdAt,
                SlaStop.fromHistory(history), null, now, calendar);
        if (response != SlaState.OVERDUE && resolution != SlaState.OVERDUE) {
            return false;
        }
        Optional<Priority> next = EscalationRules.nextPriority(priority);
        if (next.isEmpty()) {
            return false;
        }
        Priority previous = priority;
        Priority escalated = next.get();
        priority = escalated;
        prioritySetById = null;
        prioritySetAt = now;
        record(now, AuditAction.PRIORITY_CHANGED, null, status, previous, escalated, AUTO_ESCALATION_NOTE);
        return true;
    }

    /**
     * Sets or changes ticket priority (SR-04, DT-01 R7–R10, E-09, A-17..A-19).
     * On failure the ticket is left unchanged.
     *
     * @throws InvalidTicketException if actor or timestamp is missing
     * @throws InvalidTransitionException with E-09 (invalid/Unset priority), E-02 (unauthorized actor),
     *         or E-01 (finished ticket)
     */
    public void changePriority(Priority newPriority, UserAccount actor, Instant at) {
        if (actor == null) {
            throw new InvalidTicketException("actor", "actor must not be null");
        }
        if (at == null) {
            throw new InvalidTicketException("at", "at must not be null");
        }
        if (!PriorityRules.isValidAssignablePriority(newPriority)) {
            throw new InvalidTransitionException("E-09", "priority must be LOW, MEDIUM, HIGH, or CRITICAL");
        }
        if (!PriorityRules.isAuthorizedActor(actor)) {
            throw new InvalidTransitionException("E-02", "actor is not allowed to change ticket priority");
        }
        if (!PriorityRules.allowsModificationIn(status)) {
            throw new InvalidTransitionException("E-01", "priority cannot be changed in status " + status);
        }

        if (priority == Priority.CRITICAL && newPriority != Priority.CRITICAL && campusWideOutage) {
            changeOutageFlag(false, actor, at);
        }
        if (priority != newPriority) {
            record(at, AuditAction.PRIORITY_CHANGED, actor.id(), status, priority, newPriority, null);
        }
        priority = newPriority;
        prioritySetById = actor.id();
        prioritySetAt = at;
    }

    /**
     * Sets or clears the 24/7 campus-wide outage flag (SR-13, DT-01 R11–R15, E-07, E-08, A-17, A-18).
     * Clearing the flag when priority is not Critical is accepted as a no-op (R13).
     * On failure the ticket is left unchanged.
     */
    public void setCampusWideOutage(boolean outage, UserAccount actor, Instant at) {
        if (actor == null) {
            throw new InvalidTicketException("actor", "actor must not be null");
        }
        if (at == null) {
            throw new InvalidTicketException("at", "at must not be null");
        }
        if (!PriorityRules.isAuthorizedActor(actor)) {
            throw new InvalidTransitionException("E-08", "actor is not allowed to change campusWideOutage");
        }
        if (!PriorityRules.allowsModificationIn(status)) {
            throw new InvalidTransitionException("E-01", "campusWideOutage cannot be changed in status " + status);
        }
        if (outage && priority != Priority.CRITICAL) {
            throw new InvalidTransitionException("E-07", "campusWideOutage requires CRITICAL priority");
        }
        if (!outage && priority != Priority.CRITICAL) {
            return;
        }
        changeOutageFlag(outage, actor, at);
    }

    private void changeOutageFlag(boolean outage, UserAccount actor, Instant at) {
        if (campusWideOutage != outage) {
            record(at, AuditAction.CAMPUS_WIDE_OUTAGE_CHANGED, actor.id(), status, campusWideOutage, outage, null);
        }
        campusWideOutage = outage;
        campusWideOutageSetById = actor.id();
        campusWideOutageSetAt = at;
    }

    /**
     * Updates ticket classification (category and request type) during IT triage (UR-02, DT-01 A-20, #24).
     * Only active IT Technicians and IT Managers may reclassify a non-finished ticket (E-02 / E-01).
     * On failure the ticket is left unchanged.
     */
    public void reclassify(Category newCategory, RequestType newRequestType, UserAccount actor) {
        if (actor == null) {
            throw new InvalidTicketException("actor", "actor must not be null");
        }
        if (newCategory == null) {
            throw new InvalidTicketException("category", "category must not be null");
        }
        if (newRequestType == null) {
            throw new InvalidTicketException("requestType", "requestType must not be null");
        }
        if (!PriorityRules.isAuthorizedActor(actor)) {
            throw new InvalidTransitionException("E-02", "actor is not allowed to reclassify ticket");
        }
        if (!PriorityRules.allowsModificationIn(status)) {
            throw new InvalidTransitionException("E-01", "classification cannot be changed in status " + status);
        }
        category = newCategory;
        requestType = newRequestType;
    }

    public Status getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getStatusChangedAt() {
        return statusChangedAt;
    }

    public int getReopenCount() {
        return reopenCount;
    }

    /** Table and role check only, without ownership or time. Package-private: used by the methods below and tests. */
    void changeStatus(Status target, Role actorRole) {
        requirePermitted(target, actorRole);
        status = target;
    }

    /**
     * Status change by a known user (SR-05, FS-01 section 2): the role must be permitted, a technician must be
     * the assignee and a requester must own the ticket. On failure the ticket is left unchanged.
     * Transitions that need more data have their own method: {@link #assign}, {@link #resolve}, {@link #cancel}.
     * A change back to {@code ASSIGNED} is a {@link #reopen}, with its limit and time window.
     */
    public void changeStatus(Status target, UserAccount actor, Instant at) {
        requireActorAndTime(actor, at);
        if (status == Status.OPEN && target == Status.ASSIGNED) {
            throw new InvalidTicketException("assignee", "use assign() to assign an open ticket");
        }
        requirePermitted(target, actor);
        if (target == Status.RESOLVED || target == Status.CANCELLED) {
            throw new InvalidTransitionException("E-03", target + " needs a note or reason");
        }
        if (target == Status.ASSIGNED) {
            reopen(actor, at);
            return;
        }
        moveTo(target, actor.id(), null, at);
    }

    /**
     * Reopens a resolved or closed ticket back to {@code ASSIGNED} (SR-11, FS-01 T-08, TDD-05).
     * At most twice, and a closed ticket only until the end of the 7th calendar day after its closing
     * ({@link ReopenRules}). The previous technician stays assigned.
     *
     * @throws InvalidTransitionException E-01, E-02, E-04 if the time is over, or E-05 if the limit is reached
     */
    public void reopen(UserAccount actor, Instant at) {
        requireActorAndTime(actor, at);
        if (status == Status.OPEN) {
            throw new InvalidTransitionException("E-01", "an open ticket cannot be reopened");
        }
        requirePermitted(Status.ASSIGNED, actor);
        ReopenRules.requireReopenable(reopenCount, status == Status.CLOSED ? statusChangedAt : null, at);
        moveTo(Status.ASSIGNED, actor.id(), null, at);
        reopenCount++;
    }

    /**
     * Marks the ticket as resolved (SR-07, FS-01 T-06). Only the assignee, and only with a resolution note.
     *
     * @throws InvalidTransitionException E-01, E-02, or E-03 if the note is missing or blank
     */
    public void resolve(String note, UserAccount actor, Instant at) {
        requireActorAndTime(actor, at);
        requirePermitted(Status.RESOLVED, actor);
        if (note == null || note.isBlank()) {
            throw new InvalidTransitionException("E-03", "a resolution note is required");
        }
        resolutionNote = note.trim();
        resolvedAt = at;
        moveTo(Status.RESOLVED, actor.id(), resolutionNote, at);
    }

    /**
     * Closes a resolved ticket that its requester has not confirmed for 7 calendar days (SR-10, FS-01 T-07).
     * Called by the system timer, so there is no actor.
     *
     * @return true if the ticket was closed, false if it is not due
     */
    public boolean closeIfUnconfirmed(Instant now) {
        if (now == null) {
            throw new InvalidTicketException("at", "at must not be null");
        }
        if (status != Status.RESOLVED || now.isBefore(resolvedAt.plus(CONFIRMATION_PERIOD))) {
            return false;
        }
        moveTo(Status.CLOSED, null, "Closed automatically after 7 days without confirmation", now);
        return true;
    }

    /**
     * Closes a ticket waiting for requester response after 3 business days (27 business hours) with no reply
     * (SR-08, FS-01 T-05, REV-01-03). Called by the system timer, so there is no actor and no technician
     * resolution note is required; the ticket remains reopenable within the standard 7-calendar-day window.
     *
     * @return true if the ticket was closed, false if it is not waiting or not yet due
     */
    public boolean closeIfNoResponse(Instant now, BusinessCalendar calendar) {
        if (now == null) {
            throw new InvalidTicketException("now", "now must not be null");
        }
        if (calendar == null) {
            throw new InvalidTicketException("calendar", "calendar must not be null");
        }
        if (status != Status.WAITING_FOR_REQUESTER || statusChangedAt == null) {
            return false;
        }
        Instant closeAt = calendar.plusBusinessTime(statusChangedAt, NO_RESPONSE_PERIOD);
        if (now.isBefore(closeAt)) {
            return false;
        }
        moveTo(Status.CLOSED, null, AUTO_CLOSE_NO_RESPONSE_NOTE, now);
        return true;
    }

    /**
     * Cancels the ticket on behalf of its requester (SR-12, FS-01 T-09).
     *
     * @param explanation required for {@link CancellationReason#OTHER}, ignored for the other reasons
     * @throws InvalidTransitionException E-01, E-02, or E-03 if the reason or the explanation is missing
     */
    public void cancel(CancellationReason reason, String explanation, UserAccount actor, Instant at) {
        requireActorAndTime(actor, at);
        requirePermitted(Status.CANCELLED, actor);
        if (reason == null) {
            throw new InvalidTransitionException("E-03", "a cancellation reason is required");
        }
        if (reason == CancellationReason.OTHER && (explanation == null || explanation.isBlank())) {
            throw new InvalidTransitionException("E-03", "the reason \"Other\" needs an explanation");
        }
        cancellationReason = reason == CancellationReason.OTHER
                ? reason.getLabel() + ": " + explanation.trim()
                : reason.getLabel();
        moveTo(Status.CANCELLED, actor.id(), cancellationReason, at);
    }

    private static void requireActorAndTime(UserAccount actor, Instant at) {
        if (actor == null) {
            throw new InvalidTicketException("actor", "actor must not be null");
        }
        if (at == null) {
            throw new InvalidTicketException("at", "at must not be null");
        }
    }

    private void requirePermitted(Status target, Role actorRole) {
        if (!TransitionRules.isAllowed(status, target)) {
            throw new InvalidTransitionException("E-01", "transition from " + status + " to " + target + " is not allowed");
        }
        if (!TransitionRules.mayPerform(status, target, actorRole)) {
            throw new InvalidTransitionException("E-02",
                    "role " + actorRole + " may not change " + status + " to " + target);
        }
    }

    private void requirePermitted(Status target, UserAccount actor) {
        requirePermitted(target, actor.role());
        if (!actor.active() || !isInvolved(actor)) {
            throw new InvalidTransitionException("E-02", "actor is not the assignee or requester of this ticket");
        }
    }

    private void moveTo(Status target, UUID actorId, String note, Instant at) {
        Status from = status;
        status = target;
        statusChangedAt = at;
        record(at, AuditAction.STATUS_CHANGED, actorId, from, null, null, note);
    }

    private boolean isInvolved(UserAccount actor) {
        return switch (actor.role()) {
            case MANAGER -> true;
            case TECHNICIAN -> actor.id().equals(assigneeId);
            case REQUESTER -> actor.id().equals(requesterId);
        };
    }

    /** Time of the last resolution, or null if the ticket was never resolved. */
    public Instant getResolvedAt() {
        return resolvedAt;
    }

    public String getResolutionNote() {
        return resolutionNote;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public UUID getRequesterId() {
        return requesterId;
    }

    public UUID getAssigneeId() {
        return assigneeId;
    }

    public UUID getAssignedById() {
        return assignedById;
    }

    public Instant getAssignedAt() {
        return assignedAt;
    }

    public String getAssignmentReason() {
        return assignmentReason;
    }

    /**
     * Assigns or reassigns the ticket (SR-06, FS-01 T-01). On failure the ticket is left unchanged.
     *
     * @throws InvalidTicketException if actor, assignee or time is missing, the assignee is not an active
     *         technician, a required reason is blank, or the assignee is already the current assignee
     * @throws InvalidTransitionException if the status or the actor's role does not permit assignment
     */
    public void assign(UserAccount actor, UserAccount assignee, String reason, Instant at) {
        if (actor == null) {
            throw new InvalidTicketException("actor", "actor must not be null");
        }
        if (assignee == null) {
            throw new InvalidTicketException("assignee", "assignee must not be null");
        }
        if (at == null) {
            throw new InvalidTicketException("assignedAt", "assignedAt must not be null");
        }
        if (!AssignmentRules.allowsAssignmentIn(status)) {
            throw new InvalidTransitionException("E-01", "assignment not allowed in status " + status);
        }
        if (!AssignmentRules.mayAssign(actor, assignee, status, assigneeId)) {
            throw new InvalidTransitionException("E-02", "actor is not allowed to assign this ticket");
        }
        if (!AssignmentRules.isEligibleAssignee(assignee)) {
            throw new InvalidTicketException("assignee", "assignee must be an active technician");
        }
        boolean reassignment = status != Status.OPEN;
        if (reassignment && assignee.id().equals(assigneeId)) {
            throw new InvalidTicketException("assignee", "ticket is already assigned to this technician");
        }
        String note = reason == null || reason.isBlank() ? null : reason.trim();
        if (note == null && AssignmentRules.requiresReason(actor, status)) {
            throw new InvalidTicketException("reason", "a technician must give a reason to reassign");
        }

        Status from = status;
        if (!reassignment) {
            status = Status.ASSIGNED;
            statusChangedAt = at;
        }
        record(at, reassignment ? AuditAction.REASSIGNED : AuditAction.ASSIGNED, actor.id(), from,
                assigneeId, assignee.id(), note);
        assigneeId = assignee.id();
        assignedById = actor.id();
        assignedAt = at;
        assignmentReason = note;
    }
}
