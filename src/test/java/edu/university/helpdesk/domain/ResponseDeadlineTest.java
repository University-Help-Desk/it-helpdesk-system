package edu.university.helpdesk.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Set;

import org.junit.jupiter.api.Test;

/**
 * TDD-04 / SR-14, FS-02 section 6: a High ticket submitted on Monday 4 Jan 2027 at 10:00 has a
 * response target of 1 hour, so its response deadline is 11:00. All times come from a fixed clock.
 */
class ResponseDeadlineTest {

    private static final ZoneId ISTANBUL = ZoneId.of("Europe/Istanbul");
    private static final Instant SUBMITTED = at("2027-01-04T10:00:00");

    /** One second before the deadline. */
    @Test
    void highTicketIsNotOverdueOneSecondBeforeTheResponseDeadline() {
        Clock clock = Clock.fixed(at("2027-01-04T10:59:59"), ISTANBUL);

        assertNotEquals(SlaState.OVERDUE, responseStateAt(clock));
    }

    /** Exactly at the deadline the ticket is not overdue yet (FS-02 A-16). */
    @Test
    void highTicketIsNotOverdueExactlyAtTheResponseDeadline() {
        Clock clock = Clock.fixed(at("2027-01-04T11:00:00"), ISTANBUL);

        assertNotEquals(SlaState.OVERDUE, responseStateAt(clock));
    }

    /** One second after the deadline the ticket is overdue. */
    @Test
    void highTicketIsOverdueOneSecondAfterTheResponseDeadline() {
        Clock clock = Clock.fixed(at("2027-01-04T11:00:01"), ISTANBUL);

        assertEquals(SlaState.OVERDUE, responseStateAt(clock));
    }

    private static SlaState responseStateAt(Clock clock) {
        return SlaRules.responseState(Priority.HIGH, false, SUBMITTED, null, clock.instant(),
                new BusinessCalendar(Set.of()));
    }

    private static Instant at(String istanbulTime) {
        return LocalDateTime.parse(istanbulTime).atZone(ISTANBUL).toInstant();
    }
}
