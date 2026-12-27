package edu.university.helpdesk.domain;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Response and resolution deadlines and their SLA state (SR-08, SR-13, SR-14, FS-02).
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
     * Resolution deadline of a ticket; empty while the priority is Unset. It moves by the time of every
     * finished stop that began before the deadline had passed (FS-02 R-04, R-09).
     */
    static Optional<Instant> resolutionDeadline(Priority priority, boolean campusWideOutage, Instant submittedAt,
            List<SlaStop> stops, BusinessCalendar calendar) {
        return resolutionTarget(priority)
                .map(target -> deadline(target, priority, campusWideOutage, submittedAt, stops, calendar));
    }

    /**
     * State of the response deadline (FS-02 section 4). Exactly at the deadline the ticket is not overdue (A-16).
     *
     * @param respondedAt first start of work (T-02) or the time the ticket was finished; null while open
     */
    static SlaState responseState(Priority priority, boolean campusWideOutage, Instant submittedAt,
            Instant respondedAt, Instant now, BusinessCalendar calendar) {
        // The clock can stop only after the first start of work, which already ends the response time (FS-01 T-03).
        return state(responseTarget(priority), priority, campusWideOutage, submittedAt, List.of(), respondedAt, now,
                calendar);
    }

    /** State of the resolution deadline of a ticket whose clock never stopped. */
    static SlaState resolutionState(Priority priority, boolean campusWideOutage, Instant submittedAt,
            Instant resolvedAt, Instant now, BusinessCalendar calendar) {
        return resolutionState(priority, campusWideOutage, submittedAt, List.of(), resolvedAt, now, calendar);
    }

    /**
     * State of the resolution deadline (FS-02 section 4). While the clock stands still, the state stays as it was
     * when the clock stopped (R-04, DT-01 R2).
     *
     * @param stops      periods in which the clock stood still ({@link SlaStop#fromHistory})
     * @param resolvedAt time the ticket was resolved or finished; null while open, also after a reopen
     */
    static SlaState resolutionState(Priority priority, boolean campusWideOutage, Instant submittedAt,
            List<SlaStop> stops, Instant resolvedAt, Instant now, BusinessCalendar calendar) {
        return state(resolutionTarget(priority), priority, campusWideOutage, submittedAt, stops, resolvedAt, now,
                calendar);
    }

    private static SlaState state(Optional<Duration> target, Priority priority, boolean campusWideOutage,
            Instant submittedAt, List<SlaStop> stops, Instant doneAt, Instant now, BusinessCalendar calendar) {
        if (now.isBefore(submittedAt)) {
            throw new InvalidTicketException("now", "current time is before the submission (E-10)");
        }
        if (target.isEmpty()) {
            return SlaState.NOT_STARTED;
        }
        Instant deadline = deadline(target.get(), priority, campusWideOutage, submittedAt, stops, calendar);
        if (doneAt != null) {
            return doneAt.isAfter(deadline) ? SlaState.BREACHED : SlaState.MET;
        }
        boolean stopped = !stops.isEmpty() && stops.getLast().isOpen();
        Instant at = stopped ? stops.getLast().from() : now;
        if (at.isAfter(deadline)) {
            return SlaState.OVERDUE;
        }
        Duration warningTarget = target.get().multipliedBy(4).dividedBy(5);
        Duration used = usedTime(priority, campusWideOutage, submittedAt, stops, at, calendar);
        return used.compareTo(warningTarget) < 0 ? SlaState.ON_TRACK : SlaState.WARNING;
    }

    /** Submission + target, moved by every finished stop that began before the deadline had passed (R-04, R-09). */
    private static Instant deadline(Duration target, Priority priority, boolean campusWideOutage,
            Instant submittedAt, List<SlaStop> stops, BusinessCalendar calendar) {
        Duration remaining = target;
        Instant start = submittedAt;
        for (SlaStop stop : stops) {
            Instant deadline = after(remaining, priority, campusWideOutage, start, calendar);
            if (stop.isOpen() || deadline.isBefore(stop.from())) {
                return deadline;
            }
            remaining = remaining.minus(between(start, stop.from(), priority, campusWideOutage, calendar));
            start = stop.to();
        }
        return after(remaining, priority, campusWideOutage, start, calendar);
    }

    /** Time that the clock has run from the submission until {@code at}, without the stops. */
    private static Duration usedTime(Priority priority, boolean campusWideOutage, Instant submittedAt,
            List<SlaStop> stops, Instant at, BusinessCalendar calendar) {
        Duration used = Duration.ZERO;
        Instant start = submittedAt;
        for (SlaStop stop : stops) {
            if (!stop.isOpen()) {
                used = used.plus(between(start, stop.from(), priority, campusWideOutage, calendar));
                start = stop.to();
            }
        }
        return used.plus(between(start, at, priority, campusWideOutage, calendar));
    }

    /** Time that counts between two moments: 24/7 for a Critical campus-wide outage, otherwise business time. */
    private static Duration between(Instant start, Instant end, Priority priority, boolean campusWideOutage,
            BusinessCalendar calendar) {
        return countsAroundTheClock(priority, campusWideOutage)
                ? Duration.between(start, end)
                : calendar.businessTimeBetween(start, end);
    }

    /** Clock start + amount: 24/7 for a Critical campus-wide outage, otherwise business time (R-02, R-03). */
    private static Instant after(Duration amount, Priority priority, boolean campusWideOutage,
            Instant start, BusinessCalendar calendar) {
        return countsAroundTheClock(priority, campusWideOutage)
                ? start.plus(amount)
                : calendar.plusBusinessTime(start, amount);
    }

    private static boolean countsAroundTheClock(Priority priority, boolean campusWideOutage) {
        return priority == Priority.CRITICAL && campusWideOutage;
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
