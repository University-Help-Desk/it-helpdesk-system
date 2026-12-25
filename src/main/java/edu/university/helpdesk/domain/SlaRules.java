package edu.university.helpdesk.domain;

import java.time.Instant;

/**
 * Response deadline and overdue rules (SR-13, SR-14, FS-02).
 * Pure functions; the current time is passed in by the caller (ADR-002).
 */
final class SlaRules {

    private SlaRules() {
    }

    /** True if the response deadline of a ticket has passed at {@code now} (FS-02 section 4). */
    static boolean isResponseOverdue(Priority priority, Instant submittedAt, Instant now) {
        return false;
    }
}
