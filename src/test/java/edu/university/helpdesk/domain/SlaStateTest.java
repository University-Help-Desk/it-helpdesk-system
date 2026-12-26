package edu.university.helpdesk.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * TDD-04c / SR-14 v1.0, FS-02 section 4 and DT-01 part A (TC-DT-01, TC-DT-03 to TC-DT-07):
 * warning at 80 % of the target, overdue strictly after the deadline, finished work is never overdue.
 * An empty column means that the work is not done yet. The current time is always a fixed clock.
 */
class SlaStateTest {

    private static final ZoneId ISTANBUL = ZoneId.of("Europe/Istanbul");
    private static final BusinessCalendar CALENDAR =
            new BusinessCalendar(Set.of(LocalDate.parse("2027-01-01")));

    @ParameterizedTest(name = "{5}")
    @CsvSource({
        "HIGH,  2027-01-04T10:00, ,                 2027-01-04T10:47:59, ON_TRACK,    High just before 80 %",
        "HIGH,  2027-01-04T10:00, ,                 2027-01-04T10:48:00, WARNING,     High at 80 %",
        "HIGH,  2027-01-04T10:00, ,                 2027-01-04T11:00:00, WARNING,     High exactly at the deadline",
        "HIGH,  2027-01-04T10:00, ,                 2027-01-04T11:00:01, OVERDUE,     High one second after the deadline",
        "HIGH,  2027-01-08T17:00, ,                 2027-01-08T18:30:00, ON_TRACK,    Friday evening is not business time",
        "HIGH,  2027-01-08T17:00, ,                 2027-01-11T09:00:01, OVERDUE,     Monday after the skipped weekend",
        "HIGH,  2027-01-04T10:00, 2027-01-04T11:00, 2027-01-06T12:00:00, MET,         Work started exactly at the deadline",
        "HIGH,  2027-01-04T10:00, 2027-01-04T11:20, 2027-01-06T12:00:00, BREACHED,    Work started too late",
        "UNSET, 2027-01-04T10:00, ,                 2027-01-06T12:00:00, NOT_STARTED, No priority yet"
    })
    void responseState(Priority priority, String submitted, String responded, String now,
            SlaState expected, String description) {
        assertEquals(expected, SlaRules.responseState(priority, false, at(submitted), at(responded),
                clockAt(now).instant(), CALENDAR), description);
    }

    @ParameterizedTest(name = "{5}")
    @CsvSource({
        "HIGH,   2027-01-04T10:00, ,                 2027-01-04T14:00:00, WARNING,  High exactly at 4 hours",
        "HIGH,   2027-01-04T10:00, ,                 2027-01-04T14:00:01, OVERDUE,  High one second after 4 hours",
        "MEDIUM, 2027-01-04T10:00, ,                 2027-01-06T10:00:00, WARNING,  Medium exactly at 18 business hours",
        "MEDIUM, 2027-01-04T10:00, ,                 2027-01-06T10:00:01, OVERDUE,  Medium after 18 business hours",
        "LOW,    2027-01-04T10:00, ,                 2027-01-11T10:00:00, WARNING,  Low exactly at 45 business hours",
        "LOW,    2027-01-04T10:00, ,                 2027-01-11T10:00:01, OVERDUE,  Low after 45 business hours",
        "HIGH,   2027-01-04T10:00, 2027-01-04T13:00, 2027-01-08T12:00:00, MET,      Resolved in time is never overdue",
        "HIGH,   2027-01-04T10:00, 2027-01-04T15:00, 2027-01-08T12:00:00, BREACHED, Resolved late is not overdue any more"
    })
    void resolutionState(Priority priority, String submitted, String resolved, String now,
            SlaState expected, String description) {
        assertEquals(expected, SlaRules.resolutionState(priority, false, at(submitted), at(resolved),
                clockAt(now).instant(), CALENDAR), description);
    }

    /** FS-02 section 6: a Critical campus-wide outage on Saturday 03:00 has to be resolved by 05:00. */
    @Test
    void criticalOutageIsOverdueAtTheWeekend() {
        Instant submitted = at("2027-01-09T03:00");

        assertEquals(SlaState.WARNING, SlaRules.resolutionState(Priority.CRITICAL, true, submitted, null,
                clockAt("2027-01-09T05:00:00").instant(), CALENDAR));
        assertEquals(SlaState.OVERDUE, SlaRules.resolutionState(Priority.CRITICAL, true, submitted, null,
                clockAt("2027-01-09T05:00:01").instant(), CALENDAR));
    }

    /** FS-02 R-07, A-11: the state follows the new deadline, so a lower priority can clear Overdue. */
    @Test
    void loweringThePriorityCanClearOverdue() {
        Instant submitted = at("2027-01-04T10:00");
        Instant now = clockAt("2027-01-04T11:05:00").instant();

        assertEquals(SlaState.OVERDUE,
                SlaRules.responseState(Priority.HIGH, false, submitted, null, now, CALENDAR));
        assertEquals(SlaState.ON_TRACK,
                SlaRules.responseState(Priority.LOW, false, submitted, null, now, CALENDAR));
    }

    /** FS-02 R-08: clearing the outage flag counts business time again. */
    @Test
    void clearingTheOutageFlagCanClearOverdue() {
        Instant submitted = at("2027-01-09T03:00");
        Instant now = clockAt("2027-01-09T05:00:01").instant();

        assertEquals(SlaState.OVERDUE,
                SlaRules.resolutionState(Priority.CRITICAL, true, submitted, null, now, CALENDAR));
        assertEquals(SlaState.ON_TRACK,
                SlaRules.resolutionState(Priority.CRITICAL, false, submitted, null, now, CALENDAR));
    }

    /** DT-01 R10 (TC-DT-12): lowering a Critical ticket clears the outage flag, so business time counts again. */
    @Test
    void loweringACriticalOutageTicketCanClearOverdue() {
        Instant submitted = at("2027-01-09T03:00");
        Instant now = clockAt("2027-01-09T05:00:01").instant();
        UserAccount manager = new UserAccount(UUID.randomUUID(), Role.MANAGER, true);
        Ticket ticket = Ticket.create("Campus network down", "No connection in any building",
                Category.NETWORK_WIFI, RequestType.INCIDENT, "Main campus", true, submitted, UUID.randomUUID());
        ticket.changePriority(Priority.CRITICAL, manager, submitted);
        ticket.setCampusWideOutage(true, manager, submitted);

        assertEquals(SlaState.OVERDUE, resolutionStateOf(ticket, now));

        ticket.changePriority(Priority.HIGH, manager, now);

        assertEquals(SlaState.ON_TRACK, resolutionStateOf(ticket, now));
    }

    /** FS-02 E-10: a current time before the submission is a data error. */
    @Test
    void currentTimeBeforeSubmissionIsRejected() {
        InvalidTicketException ex = assertThrows(InvalidTicketException.class,
                () -> SlaRules.responseState(Priority.HIGH, false, at("2027-01-04T10:00"), null,
                        clockAt("2027-01-04T09:59:59").instant(), CALENDAR));

        assertEquals("now", ex.getField());
    }

    private static SlaState resolutionStateOf(Ticket ticket, Instant now) {
        return SlaRules.resolutionState(ticket.getPriority(), ticket.isCampusWideOutage(), ticket.getCreatedAt(),
                null, now, CALENDAR);
    }

    private static Clock clockAt(String istanbulTime) {
        return Clock.fixed(at(istanbulTime), ISTANBUL);
    }

    private static Instant at(String istanbulTime) {
        return istanbulTime == null ? null : LocalDateTime.parse(istanbulTime).atZone(ISTANBUL).toInstant();
    }
}
