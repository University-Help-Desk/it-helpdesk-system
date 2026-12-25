package edu.university.helpdesk.domain;

import java.time.Duration;
import java.time.Instant;

/**
 * Response deadline and overdue rules (SR-13, SR-14, FS-02).
 * Pure functions; the current time is passed in by the caller (ADR-002).
 */
final class SlaRules {

    /** Response target of a High ticket (FS-02 section 2). */
    private static final Duration HIGH_RESPONSE_TARGET = Duration.ofHours(1);

    private SlaRules() {
    }

    /**
     * True if the response deadline of a ticket has passed at {@code now} (FS-02 section 4).
     * Exactly at the deadline the ticket is not overdue (A-16).
     */
    static boolean isResponseOverdue(Priority priority, Instant submittedAt, Instant now) {
        return priority == Priority.HIGH && now.isAfter(highResponseDeadline(submittedAt));
    }

    /** Deadline = clock start + target (FS-02 R-03). */
    private static Instant highResponseDeadline(Instant submittedAt) {
        return submittedAt.plus(HIGH_RESPONSE_TARGET);
    }
}
