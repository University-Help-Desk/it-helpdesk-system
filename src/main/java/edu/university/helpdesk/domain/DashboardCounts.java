package edu.university.helpdesk.domain;

import java.time.Instant;
import java.util.Collection;

/** Counts of the manager dashboard (SR-15). */
public record DashboardCounts(
        long open,
        long unassigned,
        long overdue,
        long resolvedToday,
        long resolvedThisWeek) {

    public static DashboardCounts of(Collection<TicketFacts> tickets, Instant now, BusinessCalendar calendar) {
        return new DashboardCounts(0, 0, 0, 0, 0);
    }
}
