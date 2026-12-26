package edu.university.helpdesk.domain;

import java.time.Instant;
import java.util.UUID;

/** Stored values of a ticket, used to restore it with {@link Ticket#restore}. Holds data only, checks no rules. */
public record TicketState(
        UUID id,
        String title,
        String description,
        Category category,
        RequestType requestType,
        String location,
        boolean blocksWorkflow,
        Priority priority,
        boolean campusWideOutage,
        Status status,
        UUID requesterId,
        UUID assigneeId,
        Instant createdAt,
        Instant statusChangedAt,
        Instant resolvedAt,
        int reopenCount,
        String resolutionNote,
        String cancellationReason) {
}
