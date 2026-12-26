package edu.university.helpdesk.domain;

/** State of one SLA deadline (FS-02 section 4 and R-05, R-06). */
public enum SlaState {
    /** Priority is Unset, so there is no deadline yet. */
    NOT_STARTED,
    /** Less than 80 % of the target is used. */
    ON_TRACK,
    /** At least 80 % of the target is used and the deadline has not passed. */
    WARNING,
    /** The deadline has passed and the work is not done. */
    OVERDUE,
    /** The work was done on time. */
    MET,
    /** The work was done after the deadline. */
    BREACHED
}
