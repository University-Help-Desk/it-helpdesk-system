package edu.university.helpdesk.domain;

public class Ticket {

    private Status status = Status.OPEN;

    public static Ticket open() {
        return new Ticket();
    }

    public Status getStatus() {
        return status;
    }

    public void changeStatus(Status target, Role actorRole) {
    }
}
