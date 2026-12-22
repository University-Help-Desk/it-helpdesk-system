package edu.university.helpdesk.domain;

import java.util.UUID;

/**
 * Who may assign or reassign a ticket (SR-06, FS-01 T-01 and the reassignment note) and who is an
 * eligible assignee. Pure functions; the ticket applies the outcome.
 */
final class AssignmentRules {

    private AssignmentRules() {
    }

    /**
     * Assignment is offered from Open (T-01); reassignment while the ticket is active (SR-06 "open/active":
     * Assigned, In Progress, Waiting for Requester). Resolved, Closed and Cancelled tickets are not reassigned.
     */
    static boolean allowsAssignmentIn(Status status) {
        return status == Status.OPEN || isActive(status);
    }

    /** A ticket that has an assignee and is not finished. */
    static boolean isActive(Status status) {
        return status == Status.ASSIGNED || status == Status.IN_PROGRESS
                || status == Status.WAITING_FOR_REQUESTER;
    }

    /**
     * Only an active user may assign. Manager: any ticket; technician: self-assign when Open, or reassign own
     * ticket while it is active.
     */
    static boolean mayAssign(UserAccount actor, UserAccount assignee, Status status, UUID currentAssigneeId) {
        if (!actor.active()) {
            return false;
        }
        if (actor.role() == Role.MANAGER) {
            return true;
        }
        if (actor.role() != Role.TECHNICIAN) {
            return false;
        }
        return status == Status.OPEN
                ? actor.id().equals(assignee.id())
                : actor.id().equals(currentAssigneeId);
    }

    /** Only an active technician can own a ticket. */
    static boolean isEligibleAssignee(UserAccount user) {
        return user.role() == Role.TECHNICIAN && user.active();
    }

    /** A technician handing over their own ticket must justify it (SR-06). */
    static boolean requiresReason(UserAccount actor, Status status) {
        return actor.role() == Role.TECHNICIAN && isActive(status);
    }
}
