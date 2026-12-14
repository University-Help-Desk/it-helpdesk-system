package edu.university.helpdesk.domain;

/** Ticket statuses as defined in FS-01. */
public enum Status {
    OPEN,
    ASSIGNED,
    IN_PROGRESS,
    WAITING_FOR_REQUESTER,
    RESOLVED,
    CLOSED,
    CANCELLED
}
