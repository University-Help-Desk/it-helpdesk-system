package edu.university.helpdesk.domain;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * A period in which the SLA clock of a ticket stands still (FS-02 R-04, R-09): the ticket waits for the
 * requester, or it is finished until somebody reopens it.
 *
 * @param from time at which the clock stopped
 * @param to   time at which the clock continued, or null while it still stands
 */
public record SlaStop(Instant from, Instant to) {

    /** The stops of one ticket in the order of its history (SR-09); only the last one can still be open. */
    public static List<SlaStop> fromHistory(List<AuditEntry> history) {
        List<SlaStop> stops = new ArrayList<>();
        Instant stoppedAt = null;
        for (AuditEntry entry : history) {
            boolean running = EscalationRules.isRunning(entry.toStatus());
            if (!running && stoppedAt == null) {
                stoppedAt = entry.occurredAt();
            } else if (running && stoppedAt != null) {
                stops.add(new SlaStop(stoppedAt, entry.occurredAt()));
                stoppedAt = null;
            }
        }
        if (stoppedAt != null) {
            stops.add(new SlaStop(stoppedAt, null));
        }
        return List.copyOf(stops);
    }

    boolean isOpen() {
        return to == null;
    }
}
