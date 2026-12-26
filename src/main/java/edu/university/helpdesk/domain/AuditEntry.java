package edu.university.helpdesk.domain;

import java.time.Instant;
import java.util.UUID;

/**
 * One line of the ticket history (SR-09). Immutable.
 *
 * @param actorId    the user who acted, or null if the system timer did (FS-01 T-05, T-07)
 * @param fromStatus status before the action, null for {@link AuditAction#CREATED}
 * @param oldValue   previous assignee, priority or flag, null for status changes
 * @param newValue   new assignee, priority or flag, null for status changes
 */
public record AuditEntry(
        Instant occurredAt,
        AuditAction action,
        UUID actorId,
        Status fromStatus,
        Status toStatus,
        String oldValue,
        String newValue,
        String note) {

    public boolean isBySystem() {
        return actorId == null;
    }
}
