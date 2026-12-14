package edu.university.helpdesk.domain;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public class Ticket {

    /** Permitted status transitions from FS-01 (T-01 ... T-09). Roles are checked in a later cycle. */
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

    private Status status = Status.OPEN;

    public static Ticket open() {
        return new Ticket();
    }

    public Status getStatus() {
        return status;
    }

    public void changeStatus(Status target, Role actorRole) {
        if (!ALLOWED.get(status).contains(target)) {
            throw new InvalidTransitionException();
        }
        status = target;
    }
}
