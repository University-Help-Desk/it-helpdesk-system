package edu.university.helpdesk.domain;

public class InvalidTransitionException extends RuntimeException {

    public InvalidTransitionException() {
        super();
    }

    public InvalidTransitionException(String message) {
        super(message);
    }
}
