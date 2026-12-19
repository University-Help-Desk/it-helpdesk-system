package edu.university.helpdesk.domain;

import java.time.Instant;

public class Ticket {

    private Status status = Status.OPEN;

    public static Ticket open() {
        return new Ticket();
    }

    public static Ticket create(
            String title,
            String description,
            Category category,
            RequestType requestType,
            String location,
            boolean blocksWorkflow,
            Instant createdAt) {
        if (title == null || title.isBlank()) {
            throw new InvalidTicketException("title", "Title must not be blank");
        }
        return new Ticket();
    }

    public Status getStatus() {
        return status;
    }

    public void changeStatus(Status target, Role actorRole) {
        if (!TransitionRules.isAllowed(status, target)) {
            throw new InvalidTransitionException();
        }
        status = target;
    }
}
