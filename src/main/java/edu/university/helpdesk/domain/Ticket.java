package edu.university.helpdesk.domain;

import java.time.Instant;
import java.util.UUID;

public class Ticket {

    public static final String REMOTE_LOCATION = "Remote / Online";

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
    private UUID requesterId;
    private UUID assigneeId;
    private UUID assignedById;
    private Instant assignedAt;
    private String assignmentReason;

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
        if (requesterId == null) {
            throw new InvalidTicketException("requesterId", "requesterId must not be null");
        }
        Ticket ticket = create(title, description, category, requestType, location, blocksWorkflow, createdAt);
        ticket.requesterId = requesterId;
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
            campusWideOutage = false;
            campusWideOutageSetById = actor.id();
            campusWideOutageSetAt = at;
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

    public void changeStatus(Status target, Role actorRole) {
        if (!TransitionRules.isAllowed(status, target)) {
            throw new InvalidTransitionException("E-01", "transition from " + status + " to " + target + " is not allowed");
        }
        if (!TransitionRules.mayPerform(status, target, actorRole)) {
            throw new InvalidTransitionException("E-02",
                    "role " + actorRole + " may not change " + status + " to " + target);
        }
        status = target;
    }

    /**
     * Status change by a known user (SR-05, FS-01 section 2): the role must be permitted, a technician must be
     * the assignee and a requester must own the ticket. On failure the ticket is left unchanged.
     * Open to Assigned needs an assignee, so it goes through {@link #assign}.
     */
    public void changeStatus(Status target, UserAccount actor) {
        if (actor == null) {
            throw new InvalidTicketException("actor", "actor must not be null");
        }
        if (status == Status.OPEN && target == Status.ASSIGNED) {
            throw new InvalidTicketException("assignee", "use assign() to assign an open ticket");
        }
        if (TransitionRules.isAllowed(status, target) && !(actor.active() && isInvolved(actor))) {
            throw new InvalidTransitionException("E-02", "actor is not the assignee or requester of this ticket");
        }
        changeStatus(target, actor.role());
    }

    /** Marks the ticket as resolved (SR-07, FS-01 T-06). */
    public void resolve(String note, UserAccount actor, Instant at) {
        changeStatus(Status.RESOLVED, actor);
    }

    private boolean isInvolved(UserAccount actor) {
        return switch (actor.role()) {
            case MANAGER -> true;
            case TECHNICIAN -> actor.id().equals(assigneeId);
            case REQUESTER -> actor.id().equals(requesterId);
        };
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

        if (!reassignment) {
            status = Status.ASSIGNED;
            statusChangedAt = at;
        }
        assigneeId = assignee.id();
        assignedById = actor.id();
        assignedAt = at;
        assignmentReason = note;
    }
}
