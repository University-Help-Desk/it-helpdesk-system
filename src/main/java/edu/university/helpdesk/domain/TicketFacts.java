package edu.university.helpdesk.domain;

import java.time.Instant;
import java.util.UUID;

/**
 * The stored facts of one ticket that the dashboard counts need (SR-15).
 *
 * @param assigneeId      null while nobody is assigned
 * @param statusChangedAt time of the last status change
 * @param workStartedAt   first start of work (FS-01 T-02), null if work has not started
 * @param resolvedAt      time of the last resolution, null if the ticket was never resolved
 */
public record TicketFacts(
        Status status,
        Priority priority,
        boolean campusWideOutage,
        UUID assigneeId,
        Instant submittedAt,
        Instant statusChangedAt,
        Instant workStartedAt,
        Instant resolvedAt) {
}
