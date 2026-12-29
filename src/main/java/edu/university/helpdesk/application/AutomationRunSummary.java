package edu.university.helpdesk.application;

/**
 * Counts of tickets updated by one run of {@link TicketAutomationService} (#144).
 */
public record AutomationRunSummary(int closedNoResponse, int closedUnconfirmed, int escalated) {

    public int totalChanged() {
        return closedNoResponse + closedUnconfirmed + escalated;
    }
}
