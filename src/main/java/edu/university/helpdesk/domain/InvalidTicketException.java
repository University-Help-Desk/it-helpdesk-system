package edu.university.helpdesk.domain;

/** Thrown when ticket creation input violates SR-01/SR-02 validation rules. */
public class InvalidTicketException extends RuntimeException {

    private final String field;

    public InvalidTicketException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
