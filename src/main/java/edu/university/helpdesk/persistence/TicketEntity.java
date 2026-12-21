package edu.university.helpdesk.persistence;

import java.time.Instant;
import java.util.UUID;

import edu.university.helpdesk.domain.Category;
import edu.university.helpdesk.domain.Priority;
import edu.university.helpdesk.domain.RequestType;
import edu.university.helpdesk.domain.Status;
import edu.university.helpdesk.domain.Ticket;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/**
 * BL-20 (#20): row of the {@code tickets} table (Flyway V1).
 * Kept outside the domain package so the domain stays framework-free (ADR-001).
 * {@code version} is the optimistic-locking counter of ADR-003.
 */
@Entity
@Table(name = "tickets")
public class TicketEntity {

    @Id
    private UUID id;

    @Column(nullable = false, columnDefinition = "text")
    private String title;

    @Column(nullable = false, columnDefinition = "text")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Category category;

    @Enumerated(EnumType.STRING)
    @Column(name = "request_type", nullable = false, length = 20)
    private RequestType requestType;

    @Column(nullable = false, columnDefinition = "text")
    private String location;

    @Column(name = "blocks_workflow", nullable = false)
    private boolean blocksWorkflow;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Priority priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Status status;

    @Column(name = "requester_id", nullable = false)
    private UUID requesterId;

    @Column(name = "assignee_id")
    private UUID assigneeId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "status_changed_at", nullable = false)
    private Instant statusChangedAt;

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    @Column(name = "reopen_count", nullable = false)
    private int reopenCount;

    @Column(name = "resolution_note", columnDefinition = "text")
    private String resolutionNote;

    @Column(name = "cancellation_reason", columnDefinition = "text")
    private String cancellationReason;

    @Version
    private Long version;

    protected TicketEntity() {
        // for JPA
    }

    /**
     * Copies a newly created domain ticket (SR-01..SR-03) into a row for the given requester.
     */
    public static TicketEntity newTicket(Ticket ticket, UUID requesterId) {
        TicketEntity entity = new TicketEntity();
        entity.id = ticket.getId();
        entity.title = ticket.getTitle();
        entity.description = ticket.getDescription();
        entity.category = ticket.getCategory();
        entity.requestType = ticket.getRequestType();
        entity.location = ticket.getLocation();
        entity.blocksWorkflow = ticket.isBlocksWorkflow();
        entity.priority = ticket.getPriority();
        entity.status = ticket.getStatus();
        entity.requesterId = requesterId;
        entity.createdAt = ticket.getCreatedAt();
        entity.statusChangedAt = ticket.getStatusChangedAt();
        entity.reopenCount = ticket.getReopenCount();
        return entity;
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

    public UUID getRequesterId() {
        return requesterId;
    }

    public UUID getAssigneeId() {
        return assigneeId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getStatusChangedAt() {
        return statusChangedAt;
    }

    public Instant getResolvedAt() {
        return resolvedAt;
    }

    public int getReopenCount() {
        return reopenCount;
    }

    public String getResolutionNote() {
        return resolutionNote;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public Long getVersion() {
        return version;
    }
}
