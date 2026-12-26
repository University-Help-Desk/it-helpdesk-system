package edu.university.helpdesk.domain;

/** Fixed cancellation reasons (SR-12, REV-01-08). {@link #OTHER} needs an explanation. */
public enum CancellationReason {

    SOLVED_IT_MYSELF("Solved it myself"),
    OPENED_BY_MISTAKE("Opened by mistake"),
    NO_LONGER_NEEDED("No longer needed"),
    OTHER("Other");

    private final String label;

    CancellationReason(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
