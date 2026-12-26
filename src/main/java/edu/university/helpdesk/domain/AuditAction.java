package edu.university.helpdesk.domain;

/** What happened to the ticket (SR-09). */
public enum AuditAction {
    CREATED,
    ASSIGNED,
    REASSIGNED,
    STATUS_CHANGED,
    PRIORITY_CHANGED,
    CAMPUS_WIDE_OUTAGE_CHANGED
}
