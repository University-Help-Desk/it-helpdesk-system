package edu.university.helpdesk.domain;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class TicketTest {

    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2027-01-04T07:00:00Z"), ZoneOffset.UTC);

    /** TDD-01 / SR-01: a ticket with a blank title is rejected and not created. */
    @Test
    void rejectsTicketWithBlankTitle() {
        assertThrows(InvalidTicketException.class, () -> Ticket.create(
                "   ",
                "Projector shows no HDMI signal.",
                Category.CLASSROOM_EQUIPMENT,
                RequestType.INCIDENT,
                "Building B, Room 204",
                true,
                FIXED_CLOCK.instant()));
    }
}
