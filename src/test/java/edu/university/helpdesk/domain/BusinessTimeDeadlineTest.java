package edu.university.helpdesk.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * TDD-04b / SR-13, FS-02 sections 2, 3 and 6: the response deadline counts only business time
 * (Mon-Fri 08:30-17:30, no public holidays), except for a Critical campus-wide outage (24/7).
 */
class BusinessTimeDeadlineTest {

    private static final ZoneId ISTANBUL = ZoneId.of("Europe/Istanbul");
    private static final BusinessCalendar CALENDAR =
            new BusinessCalendar(Set.of(LocalDate.parse("2027-01-01")));

    @ParameterizedTest(name = "{4}")
    @CsvSource({
        "HIGH,     false, 2027-01-04T10:00, 2027-01-04T11:00, High inside business hours",
        "MEDIUM,   false, 2027-01-04T16:00, 2027-01-05T11:00, Medium continues the next morning",
        "LOW,      false, 2027-01-04T09:00, 2027-01-05T09:00, Low takes one business day of 9 hours",
        "LOW,      false, 2027-01-09T10:00, 2027-01-11T17:30, Low on Saturday ends at Monday closing time",
        "HIGH,     false, 2027-01-08T17:00, 2027-01-11T09:00, High on Friday evening skips the weekend",
        "HIGH,     false, 2027-01-04T17:30, 2027-01-05T09:30, High at closing time starts the next day",
        "MEDIUM,   false, 2026-12-31T16:00, 2027-01-04T11:00, Medium skips the public holiday and the weekend",
        "CRITICAL, true,  2027-01-09T03:00, 2027-01-09T03:15, Critical outage counts 24/7",
        "CRITICAL, false, 2027-01-09T03:00, 2027-01-11T08:45, Critical without outage counts business time"
    })
    void responseDeadlineFollowsTheTargetAndTheBusinessCalendar(
            Priority priority, boolean outage, String submitted, String expected, String description) {
        Optional<Instant> deadline = SlaRules.responseDeadline(priority, outage, at(submitted), CALENDAR);

        assertEquals(Optional.of(at(expected)), deadline, description);
    }

    /** FS-02 R-06: without a priority there is no deadline. */
    @Test
    void unsetPriorityHasNoResponseDeadline() {
        assertEquals(Optional.empty(),
                SlaRules.responseDeadline(Priority.UNSET, false, at("2027-01-04T10:00"), CALENDAR));
    }

    private static Instant at(String istanbulTime) {
        return LocalDateTime.parse(istanbulTime).atZone(ISTANBUL).toInstant();
    }
}
