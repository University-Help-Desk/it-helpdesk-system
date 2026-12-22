package edu.university.helpdesk.domain;

/** Rejected status change. The code is the FS-01 error code (E-01, E-02, ...). */
public class InvalidTransitionException extends RuntimeException {

    private final String code;

    public InvalidTransitionException() {
        this.code = null;
    }

    public InvalidTransitionException(String code) {
        super(code);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
