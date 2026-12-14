package edu.university.helpdesk.domain;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/** Permitted status transitions from FS-01 (T-01 ... T-09). Roles and conditions are added in later cycles. */
final class TransitionRules {

    private static final Map<Status, Set<Status>> ALLOWED = new EnumMap<>(Status.class);

    static {
        ALLOWED.put(Status.OPEN, EnumSet.of(Status.ASSIGNED, Status.CANCELLED));
        ALLOWED.put(Status.ASSIGNED, EnumSet.of(Status.IN_PROGRESS, Status.CANCELLED));
        ALLOWED.put(Status.IN_PROGRESS,
                EnumSet.of(Status.WAITING_FOR_REQUESTER, Status.RESOLVED, Status.CANCELLED));
        ALLOWED.put(Status.WAITING_FOR_REQUESTER,
                EnumSet.of(Status.IN_PROGRESS, Status.CLOSED, Status.CANCELLED));
        ALLOWED.put(Status.RESOLVED, EnumSet.of(Status.CLOSED, Status.ASSIGNED));
        ALLOWED.put(Status.CLOSED, EnumSet.of(Status.ASSIGNED));
        ALLOWED.put(Status.CANCELLED, EnumSet.noneOf(Status.class));
    }

    private TransitionRules() {
    }

    static boolean isAllowed(Status from, Status to) {
        return ALLOWED.get(from).contains(to);
    }
}
