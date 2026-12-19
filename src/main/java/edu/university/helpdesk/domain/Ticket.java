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
        requireNonBlank(title, "title");
        return new Ticket();
    }

    private static String requireNonBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new InvalidTicketException(field, field + " must not be blank");
        }
        return value.trim();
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
