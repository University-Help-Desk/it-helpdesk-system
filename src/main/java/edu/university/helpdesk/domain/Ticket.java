package edu.university.helpdesk.domain;

import java.time.Clock;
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
    private Status status = Status.OPEN;
    private Instant createdAt;
    private Instant statusChangedAt;
    private int reopenCount;
    private String assigneeId;
    private String assignedById;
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
            throw new InvalidTransitionException();
        }
        status = target;
    }

    public String getAssigneeId() {
        return assigneeId;
    }

    public String getAssignedById() {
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
     * @throws InvalidTicketException if actor, assignee or clock is missing, the assignee is not an active
     *         technician, a required reason is blank, or the assignee is already the current assignee
     * @throws InvalidTransitionException if the status or the actor's role does not permit assignment
     */
    public void assign(UserAccount actor, UserAccount assignee, String reason, Clock clock) {
        if (actor == null) {
            throw new InvalidTicketException("actor", "actor must not be null");
        }
        if (assignee == null) {
            throw new InvalidTicketException("assignee", "assignee must not be null");
        }
        if (clock == null) {
            throw new InvalidTicketException("clock", "clock must not be null");
        }
        if (status != Status.OPEN && status != Status.ASSIGNED) {
            throw new InvalidTransitionException("assignment not allowed in status " + status);
        }
        boolean reassignment = status == Status.ASSIGNED;
        boolean manager = actor.role() == Role.MANAGER;
        boolean technician = actor.role() == Role.TECHNICIAN && actor.active();
        boolean selfAssignment = !reassignment && technician && actor.id().equals(assignee.id());
        boolean ownReassignment = reassignment && technician && actor.id().equals(assigneeId);
        if (!manager && !selfAssignment && !ownReassignment) {
            throw new InvalidTransitionException("actor is not allowed to assign this ticket");
        }
        if (assignee.role() != Role.TECHNICIAN || !assignee.active()) {
            throw new InvalidTicketException("assignee", "assignee must be an active technician");
        }
        if (reassignment && assignee.id().equals(assigneeId)) {
            throw new InvalidTicketException("assignee", "ticket is already assigned to this technician");
        }
        String note = reason == null || reason.isBlank() ? null : reason.trim();
        if (ownReassignment && note == null) {
            throw new InvalidTicketException("reason", "a technician must give a reason to reassign");
        }

        Instant now = clock.instant();
        if (!reassignment) {
            status = Status.ASSIGNED;
            statusChangedAt = now;
        }
        assigneeId = assignee.id();
        assignedById = actor.id();
        assignedAt = now;
        assignmentReason = note;
    }
}
