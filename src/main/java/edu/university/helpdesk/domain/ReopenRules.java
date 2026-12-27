package edu.university.helpdesk.domain;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/** When a resolved or closed ticket may be reopened (SR-11, FS-01 T-08). {@link Ticket} applies the result. */
final class ReopenRules {

    /** A ticket can be reopened at most twice. */
    private static final int MAX_REOPENS = 2;

    /** Calendar days after the closing day on which a closed ticket can still be reopened. */
    private static final int WINDOW_DAYS = 7;

    private static final ZoneId ISTANBUL = ZoneId.of("Europe/Istanbul");

    private ReopenRules() {
    }

    /**
     * @param closedAt closing time, or null if the ticket is only resolved (then there is no time limit)
     * @throws InvalidTransitionException E-05 if the limit is reached, E-04 if the time is over
     */
    static void requireReopenable(int reopenCount, Instant closedAt, Instant at) {
        if (reopenCount >= MAX_REOPENS) {
            throw new InvalidTransitionException("E-05", "the ticket was already reopened " + MAX_REOPENS + " times");
        }
        if (closedAt != null && day(at).isAfter(day(closedAt).plusDays(WINDOW_DAYS))) {
            throw new InvalidTransitionException("E-04",
                    "the ticket was closed more than " + WINDOW_DAYS + " days ago");
        }
    }

    private static LocalDate day(Instant instant) {
        return instant.atZone(ISTANBUL).toLocalDate();
    }
}
