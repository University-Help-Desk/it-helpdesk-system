package edu.university.helpdesk.domain;

import java.time.Instant;
import java.util.Collection;
import java.util.EnumSet;
import java.util.Set;

/**
 * Counts of the manager dashboard (SR-15).
 *
 * @param open             tickets that are not finished
 * @param unassigned       open tickets without an assignee
 * @param overdue          open tickets with at least one overdue deadline (FS-02 section 4)
 * @param resolvedToday    tickets resolved since midnight and not reopened (Europe/Istanbul)
 * @param resolvedThisWeek tickets resolved since Monday 00:00 and not reopened (Europe/Istanbul)
 */
public record DashboardCounts(
        long open,
        long unassigned,
        long overdue,
        long resolvedToday,
        long resolvedThisWeek) {

    /** Statuses of a ticket that is not finished. */
    public static final Set<Status> OPEN_STATUSES = Set.copyOf(
            EnumSet.of(Status.OPEN, Status.ASSIGNED, Status.IN_PROGRESS, Status.WAITING_FOR_REQUESTER));

    public static DashboardCounts of(Collection<TicketFacts> tickets, Instant now, BusinessCalendar calendar) {
        Instant today = calendar.startOfDay(now);
        Instant thisWeek = calendar.startOfWeek(now);
        long open = 0;
        long unassigned = 0;
        long overdue = 0;
        long resolvedToday = 0;
        long resolvedThisWeek = 0;
        for (TicketFacts ticket : tickets) {
            if (OPEN_STATUSES.contains(ticket.status())) {
                open++;
                unassigned += ticket.assigneeId() == null ? 1 : 0;
                overdue += isOverdue(ticket, now, calendar) ? 1 : 0;
            } else if (ticket.status() != Status.CANCELLED && ticket.resolvedAt() != null) {
                resolvedToday += ticket.resolvedAt().isBefore(today) ? 0 : 1;
                resolvedThisWeek += ticket.resolvedAt().isBefore(thisWeek) ? 0 : 1;
            }
        }
        return new DashboardCounts(open, unassigned, overdue, resolvedToday, resolvedThisWeek);
    }

    private static boolean isOverdue(TicketFacts ticket, Instant now, BusinessCalendar calendar) {
        // While the ticket waits for the requester, its state stays as it was before the pause (FS-02 R-04).
        Instant at = ticket.status() == Status.WAITING_FOR_REQUESTER ? ticket.statusChangedAt() : now;
        if (at.isBefore(ticket.submittedAt())) {
            return false;
        }
        // The campus-wide outage flag is not stored yet, so business time applies to every ticket.
        SlaState response = SlaRules.responseState(ticket.priority(), false, ticket.submittedAt(),
                ticket.workStartedAt(), at, calendar);
        SlaState resolution = SlaRules.resolutionState(ticket.priority(), false, ticket.submittedAt(),
                null, at, calendar);
        return response == SlaState.OVERDUE || resolution == SlaState.OVERDUE;
    }
}
