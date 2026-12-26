package edu.university.helpdesk.domain;

import java.util.Optional;

/**
 * Priority-based automatic escalation rules on SLA breach (CHG-01 #115, SR-14 v1.1, DT-01 R6 v1.1, #32).
 * Pure functions; {@link Ticket} applies the outcome and records the system audit entry.
 */
final class EscalationRules {

    private EscalationRules() {
    }

    /** Only running tickets (Open, Assigned, In Progress) may auto-escalate; paused and finished never do. */
    static boolean isRunning(Status status) {
        return status == Status.OPEN
                || status == Status.ASSIGNED
                || status == Status.IN_PROGRESS;
    }

    /**
     * One-level priority step on SLA breach (Low -> Medium -> High -> Critical).
     * Unset and already-Critical tickets do not step further.
     */
    static Optional<Priority> nextPriority(Priority current) {
        if (current == null) {
            return Optional.empty();
        }
        return switch (current) {
            case LOW -> Optional.of(Priority.MEDIUM);
            case MEDIUM -> Optional.of(Priority.HIGH);
            case HIGH -> Optional.of(Priority.CRITICAL);
            case CRITICAL, UNSET -> Optional.empty();
        };
    }
}
