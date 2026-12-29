package edu.university.helpdesk.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

/**
 * SR-08 (FS-01 T-05, REV-01-03, #144): automatic closing of {@code WAITING_FOR_REQUESTER} tickets
 * after 3 business days (27 business hours) with no requester reply, with system audit note and no
 * technician resolution note required.
 */
class TicketAutoCloseTest {

    private static final ZoneId ISTANBUL = ZoneId.of("Europe/Istanbul");
    private static final BusinessCalendar CALENDAR =
            new BusinessCalendar(Set.of(LocalDate.parse("2027-01-01")));

    private static final UserAccount REQUESTER = new UserAccount(UUID.randomUUID(), Role.REQUESTER, true);
    private static final UserAccount TECH = new UserAccount(UUID.randomUUID(), Role.TECHNICIAN, true);
    private static final UserAccount MANAGER = new UserAccount(UUID.randomUUID(), Role.MANAGER, true);

    @Test
    void waitingTicketStaysOpenOneSecondBeforeThreeBusinessDays() {
        Ticket ticket = waitingSince(at("2027-01-04T10:00:00"));

        // Mon 10:00 + 27 business hours = Thu 10:00:00; 09:59:59 is 1 second early
        assertThat(ticket.closeIfNoResponse(at("2027-01-07T09:59:59"), CALENDAR)).isFalse();
        assertThat(ticket.getStatus()).isEqualTo(Status.WAITING_FOR_REQUESTER);
    }

    @Test
    void waitingTicketClosesAtExactThreeBusinessDaysWithSystemNote() {
        Ticket ticket = waitingSince(at("2027-01-04T10:00:00"));

        assertThat(ticket.closeIfNoResponse(at("2027-01-07T10:00:00"), CALENDAR)).isTrue();
        assertThat(ticket.getStatus()).isEqualTo(Status.CLOSED);
        assertThat(ticket.getResolutionNote()).isNull();

        AuditEntry last = ticket.getHistory().getLast();
        assertThat(last.isBySystem()).isTrue();
        assertThat(last.action()).isEqualTo(AuditAction.STATUS_CHANGED);
        assertThat(last.fromStatus()).isEqualTo(Status.WAITING_FOR_REQUESTER);
        assertThat(last.toStatus()).isEqualTo(Status.CLOSED);
        assertThat(last.note()).isEqualTo(Ticket.AUTO_CLOSE_NO_RESPONSE_NOTE);
    }

    @Test
    void threeBusinessDaysSkipPublicHolidayAndWeekend() {
        // Thu 2026-12-31 10:00 -> 7.5h Thu, Fri Jan 1 holiday, Sat/Sun weekend, 9h Mon, 9h Tue (25.5h), 1.5h Wed -> Wed 10:00
        Ticket ticket = waitingSince(at("2026-12-31T10:00:00"));

        assertThat(ticket.closeIfNoResponse(at("2027-01-06T09:59:59"), CALENDAR)).isFalse();
        assertThat(ticket.closeIfNoResponse(at("2027-01-06T10:00:00"), CALENDAR)).isTrue();
        assertThat(ticket.getStatus()).isEqualTo(Status.CLOSED);
    }

    @Test
    void autoClosedUnansweredTicketCanBeReopenedWithinSevenCalendarDays() {
        Ticket ticket = waitingSince(at("2027-01-04T10:00:00"));
        assertThat(ticket.closeIfNoResponse(at("2027-01-07T10:00:00"), CALENDAR)).isTrue();

        // REV-01-03: requester can reopen within standard 7-calendar-day window
        ticket.reopen(REQUESTER, at("2027-01-14T23:59:00"));

        assertThat(ticket.getStatus()).isEqualTo(Status.ASSIGNED);
        assertThat(ticket.getReopenCount()).isEqualTo(1);
    }

    @Test
    void nonWaitingTicketsAreNotClosedByNoResponseRule() {
        Ticket inProgress = Ticket.create("No audio", "Speaker silent", Category.CLASSROOM_EQUIPMENT,
                RequestType.INCIDENT, "Room 101", false, at("2027-01-04T09:00:00"), REQUESTER.id());
        inProgress.assign(MANAGER, TECH, null, at("2027-01-04T09:05:00"));
        inProgress.changeStatus(Status.IN_PROGRESS, TECH, at("2027-01-04T09:10:00"));

        assertThat(inProgress.closeIfNoResponse(at("2027-01-15T10:00:00"), CALENDAR)).isFalse();
        assertThat(inProgress.getStatus()).isEqualTo(Status.IN_PROGRESS);
    }

    @Test
    void nullArgumentsAreRejected() {
        Ticket ticket = waitingSince(at("2027-01-04T10:00:00"));

        assertThrows(InvalidTicketException.class, () -> ticket.closeIfNoResponse(null, CALENDAR));
        assertThrows(InvalidTicketException.class, () -> ticket.closeIfNoResponse(at("2027-01-07T10:00:00"), null));
    }

    private static Ticket waitingSince(Instant waitingAt) {
        Instant created = waitingAt.minusSeconds(1800);
        Ticket ticket = Ticket.create("VPN timeout", "Drops every 5 min", Category.NETWORK_WIFI,
                RequestType.INCIDENT, "Office 202", false, created, REQUESTER.id());
        ticket.assign(MANAGER, TECH, null, created.plusSeconds(300));
        ticket.changeStatus(Status.IN_PROGRESS, TECH, created.plusSeconds(600));
        ticket.changeStatus(Status.WAITING_FOR_REQUESTER, TECH, waitingAt);
        return ticket;
    }

    private static Instant at(String localDateTime) {
        return LocalDateTime.parse(localDateTime).atZone(ISTANBUL).toInstant();
    }
}
