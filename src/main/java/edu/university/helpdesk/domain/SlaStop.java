package edu.university.helpdesk.domain;

import java.time.Instant;
import java.util.List;

/**
 * A period in which the SLA clock of a ticket stands still (FS-02 R-04, R-09): the ticket waits for the
 * requester, or it is finished until somebody reopens it.
 *
 * @param from time at which the clock stopped
 * @param to   time at which the clock continued, or null while it still stands
 */
public record SlaStop(Instant from, Instant to) {

    /** The stops of one ticket in the order of its history (SR-09). Not implemented yet (#122). */
    public static List<SlaStop> fromHistory(List<AuditEntry> history) {
        return List.of();
    }
}
