package edu.university.helpdesk.domain;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Response and resolution deadlines and their SLA state (SR-13, SR-14 v1.0, FS-02).
 * Pure functions; the current time is passed in by the caller (ADR-002).
 */
final class SlaRules {

    private SlaRules() {
    }

    /** Response deadline of a ticket; empty while the priority is Unset (FS-02 R-02, R-03, R-06). */
    static Optional<Instant> responseDeadline(
            Priority priority, boolean campusWideOutage, Instant submittedAt, BusinessCalendar calendar) {
        return responseTarget(priority)
                .map(target -> after(target, priority, campusWideOutage, submittedAt, calendar));
    }

    /**
     * State of the response deadline (FS-02 section 4). Exactly at the deadline the ticket is not overdue (A-16).
     *
     * @param respondedAt first start of work (T-02) or the time the ticket was finished; null while open
     */
    static SlaState responseState(Priority priority, boolean campusWideOutage, Instant submittedAt,
            Instant respondedAt, Instant now, BusinessCalendar calendar) {
        return state(responseTarget(priority), priority, campusWideOutage, submittedAt, respondedAt, now, calendar);
    }

    /**
     * State of the resolution deadline (FS-02 section 4).
     *
     * @param resolvedAt time the ticket was resolved or finished; null while open
     */
    static SlaState resolutionState(Priority priority, boolean campusWideOutage, Instant submittedAt,
            Instant resolvedAt, Instant now, BusinessCalendar calendar) {
        return state(resolutionTarget(priority), priority, campusWideOutage, submittedAt, resolvedAt, now, calendar);
    }

    /** Resolution deadline of a ticket; empty while the priority is Unset. The stops are not used yet (#122). */
    static Optional<Instant> resolutionDeadline(Priority priority, boolean campusWideOutage, Instant submittedAt,
            List<SlaStop> stops, BusinessCalendar calendar) {
        return resolutionTarget(priority)
                .map(target -> after(target, priority, campusWideOutage, submittedAt, calendar));
    }

    /** State of the resolution deadline (FS-02 section 4). The stops are not used yet (#122). */
    static SlaState resolutionState(Priority priority, boolean campusWideOutage, Instant submittedAt,
            List<SlaStop> stops, Instant resolvedAt, Instant now, BusinessCalendar calendar) {
        return resolutionState(priority, campusWideOutage, submittedAt, resolvedAt, now, calendar);
    }

    private static SlaState state(Optional<Duration> target, Priority priority, boolean campusWideOutage,
            Instant submittedAt, Instant doneAt, Instant now, BusinessCalendar calendar) {
        if (now.isBefore(submittedAt)) {
            throw new InvalidTicketException("now", "current time is before the submission (E-10)");
        }
        if (target.isEmpty()) {
            return SlaState.NOT_STARTED;
        }
        Instant deadline = after(target.get(), priority, campusWideOutage, submittedAt, calendar);
        if (doneAt != null) {
            return doneAt.isAfter(deadline) ? SlaState.BREACHED : SlaState.MET;
        }
        if (now.isAfter(deadline)) {
            return SlaState.OVERDUE;
        }
        Duration warningTarget = target.get().multipliedBy(4).dividedBy(5);
        Instant warningAt = after(warningTarget, priority, campusWideOutage, submittedAt, calendar);
        return now.isBefore(warningAt) ? SlaState.ON_TRACK : SlaState.WARNING;
    }

    /** Clock start + amount: 24/7 for a Critical campus-wide outage, otherwise business time (R-02, R-03). */
    private static Instant after(Duration amount, Priority priority, boolean campusWideOutage,
            Instant submittedAt, BusinessCalendar calendar) {
        return priority == Priority.CRITICAL && campusWideOutage
                ? submittedAt.plus(amount)
                : calendar.plusBusinessTime(submittedAt, amount);
    }

    /** Response targets (FS-02 section 2); one business day is 9 hours (A-07). */
    private static Optional<Duration> responseTarget(Priority priority) {
        return switch (priority) {
            case CRITICAL -> Optional.of(Duration.ofMinutes(15));
            case HIGH -> Optional.of(Duration.ofHours(1));
            case MEDIUM -> Optional.of(Duration.ofHours(4));
            case LOW -> Optional.of(Duration.ofHours(9));
            case UNSET -> Optional.empty();
        };
    }

    /** Resolution targets (FS-02 section 2); one business day is 9 hours (A-07). */
    private static Optional<Duration> resolutionTarget(Priority priority) {
        return switch (priority) {
            case CRITICAL -> Optional.of(Duration.ofHours(2));
            case HIGH -> Optional.of(Duration.ofHours(4));
            case MEDIUM -> Optional.of(Duration.ofHours(18));
            case LOW -> Optional.of(Duration.ofHours(45));
            case UNSET -> Optional.empty();
        };
    }
}
