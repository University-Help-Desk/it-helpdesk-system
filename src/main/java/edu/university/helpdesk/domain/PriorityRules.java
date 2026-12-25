package edu.university.helpdesk.domain;

/**
 * Classification, priority, and 24/7 campus-wide outage rules (SR-04, UR-02, DT-01 R7–R15, A-17..A-19).
 * Pure functions; {@link Ticket} applies the outcome.
 */
final class PriorityRules {

    private PriorityRules() {
    }

    /**
     * Priority, classification, and campus-wide outage flag may be modified while the ticket is
     * running (Open, Assigned, In Progress) or paused (Waiting for Requester, A-19).
     * Finished tickets (Resolved, Closed, Cancelled) are locked (R9, R14, A-18).
     */
    static boolean allowsModificationIn(Status status) {
        return status == Status.OPEN
                || status == Status.ASSIGNED
                || status == Status.IN_PROGRESS
                || status == Status.WAITING_FOR_REQUESTER;
    }

    /** Only active IT Technicians and IT Managers may classify or change priority / outage flag (SR-04, R7, R8, R15). */
    static boolean isAuthorizedActor(UserAccount actor) {
        return actor.active() && (actor.role() == Role.TECHNICIAN || actor.role() == Role.MANAGER);
    }

    /** A manually assigned priority must be Low, Medium, High, or Critical — never null or Unset (DT-01 E-09). */
    static boolean isValidAssignablePriority(Priority priority) {
        return priority != null && priority != Priority.UNSET;
    }
}
