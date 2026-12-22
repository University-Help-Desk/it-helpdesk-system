package edu.university.helpdesk.domain;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Permitted status transitions and the roles that may perform them (FS-01 T-01 ... T-09).
 * Ownership (assignee, own ticket), guards (note, reason, time windows, reopen limit) and the
 * system timer (T-05, timer part of T-07) are added in later cycles.
 */
final class TransitionRules {

    private static final Map<Status, Map<Status, Set<Role>>> RULES = new EnumMap<>(Status.class);

    static {
        for (Status s : Status.values()) {
            RULES.put(s, new EnumMap<>(Status.class));
        }
        allow(Status.OPEN, Status.ASSIGNED, Role.MANAGER, Role.TECHNICIAN);           // T-01
        allow(Status.ASSIGNED, Status.IN_PROGRESS, Role.TECHNICIAN);                  // T-02
        allow(Status.IN_PROGRESS, Status.WAITING_FOR_REQUESTER, Role.TECHNICIAN);     // T-03
        allow(Status.WAITING_FOR_REQUESTER, Status.IN_PROGRESS, Role.REQUESTER, Role.TECHNICIAN); // T-04
        allow(Status.WAITING_FOR_REQUESTER, Status.CLOSED);                           // T-05: system timer only
        allow(Status.IN_PROGRESS, Status.RESOLVED, Role.TECHNICIAN);                  // T-06
        allow(Status.RESOLVED, Status.CLOSED, Role.REQUESTER);                        // T-07 (timer later)
        allow(Status.RESOLVED, Status.ASSIGNED, Role.REQUESTER, Role.MANAGER);        // T-08
        allow(Status.CLOSED, Status.ASSIGNED, Role.REQUESTER, Role.MANAGER);          // T-08
        for (Status from : EnumSet.of(Status.OPEN, Status.ASSIGNED, Status.IN_PROGRESS,
                Status.WAITING_FOR_REQUESTER)) {
            allow(from, Status.CANCELLED, Role.REQUESTER);                            // T-09
        }
    }

    private TransitionRules() {
    }

    private static void allow(Status from, Status to, Role... roles) {
        Set<Role> set = EnumSet.noneOf(Role.class);
        for (Role r : roles) {
            set.add(r);
        }
        RULES.get(from).put(to, set);
    }

    static boolean isAllowed(Status from, Status to) {
        return RULES.get(from).containsKey(to);
    }

    static boolean mayPerform(Status from, Status to, Role role) {
        return isAllowed(from, to) && RULES.get(from).get(to).contains(role);
    }
}
