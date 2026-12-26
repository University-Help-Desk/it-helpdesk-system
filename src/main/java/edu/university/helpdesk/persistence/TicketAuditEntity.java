package edu.university.helpdesk.persistence;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.Immutable;

import edu.university.helpdesk.domain.AuditAction;
import edu.university.helpdesk.domain.AuditEntry;
import edu.university.helpdesk.domain.Status;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * BL-30 (#30) / SR-09: row of the {@code ticket_audit} table. Rows are only added, never changed.
 */
@Entity
@Immutable
@Table(name = "ticket_audit")
public class TicketAuditEntity {

    /** Who acted: a user, or the system timer (then there is no actor id). */
    public enum ActorType {
        USER,
        SYSTEM
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ticket_id", nullable = false)
    private UUID ticketId;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AuditAction action;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_status", length = 30)
    private Status fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_status", length = 30)
    private Status toStatus;

    @Column(name = "old_value", columnDefinition = "text")
    private String oldValue;

    @Column(name = "new_value", columnDefinition = "text")
    private String newValue;

    @Column(columnDefinition = "text")
    private String note;

    @Enumerated(EnumType.STRING)
    @Column(name = "actor_type", nullable = false, length = 10)
    private ActorType actorType;

    @Column(name = "actor_id")
    private UUID actorId;

    protected TicketAuditEntity() {
        // for JPA
    }

    public static TicketAuditEntity of(UUID ticketId, AuditEntry entry) {
        TicketAuditEntity row = new TicketAuditEntity();
        row.ticketId = ticketId;
        row.occurredAt = entry.occurredAt();
        row.action = entry.action();
        row.fromStatus = entry.fromStatus();
        row.toStatus = entry.toStatus();
        row.oldValue = entry.oldValue();
        row.newValue = entry.newValue();
        row.note = entry.note();
        row.actorType = entry.isBySystem() ? ActorType.SYSTEM : ActorType.USER;
        row.actorId = entry.actorId();
        return row;
    }

    public AuditEntry toEntry() {
        return new AuditEntry(occurredAt, action, actorId, fromStatus, toStatus, oldValue, newValue, note);
    }

    public Long getId() {
        return id;
    }

    public UUID getTicketId() {
        return ticketId;
    }

    public ActorType getActorType() {
        return actorType;
    }
}
