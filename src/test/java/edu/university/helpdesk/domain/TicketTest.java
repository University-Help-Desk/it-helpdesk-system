package edu.university.helpdesk.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class TicketTest {

    private static final Instant FIXED_INSTANT = Instant.parse("2027-01-04T07:00:00Z");
    private static final Clock FIXED_CLOCK = Clock.fixed(FIXED_INSTANT, ZoneOffset.UTC);

    /** TDD-01 / SR-01: a ticket with a blank title is rejected and not created. */
    @Test
    void rejectsTicketWithBlankTitle() {
        InvalidTicketException ex = assertThrows(InvalidTicketException.class, () -> Ticket.create(
                "   ",
                "Projector shows no HDMI signal.",
                Category.CLASSROOM_EQUIPMENT,
                RequestType.INCIDENT,
                "Building B, Room 204",
                true,
                FIXED_CLOCK.instant()));
        assertEquals("title", ex.getField());
    }

    @Test
    void rejectsTicketWithNullTitle() {
        InvalidTicketException ex = assertThrows(InvalidTicketException.class, () -> Ticket.create(
                null,
                "Wi-Fi drops repeatedly in lab.",
                Category.NETWORK_WIFI,
                RequestType.INCIDENT,
                "Building A, Lab 101",
                false,
                FIXED_CLOCK.instant()));
        assertEquals("title", ex.getField());
    }

    @Test
    void rejectsTicketWithNullDescription() {
        InvalidTicketException ex = assertThrows(InvalidTicketException.class, () -> Ticket.create(
                "Printer jam",
                null,
                Category.HARDWARE,
                RequestType.INCIDENT,
                "Library Floor 2",
                false,
                FIXED_CLOCK.instant()));
        assertEquals("description", ex.getField());
    }

    @Test
    void rejectsTicketWithBlankDescription() {
        InvalidTicketException ex = assertThrows(InvalidTicketException.class, () -> Ticket.create(
                "Printer jam",
                "   ",
                Category.HARDWARE,
                RequestType.INCIDENT,
                "Library Floor 2",
                false,
                FIXED_CLOCK.instant()));
        assertEquals("description", ex.getField());
    }

    @Test
    void rejectsTicketWithNullCategory() {
        InvalidTicketException ex = assertThrows(InvalidTicketException.class, () -> Ticket.create(
                "Install IDE",
                "Need IntelliJ installed on lab PCs.",
                null,
                RequestType.SERVICE_REQUEST,
                "Building C, Lab 305",
                false,
                FIXED_CLOCK.instant()));
        assertEquals("category", ex.getField());
    }

    @Test
    void rejectsTicketWithNullRequestType() {
        InvalidTicketException ex = assertThrows(InvalidTicketException.class, () -> Ticket.create(
                "Install IDE",
                "Need IntelliJ installed on lab PCs.",
                Category.SOFTWARE,
                null,
                "Building C, Lab 305",
                false,
                FIXED_CLOCK.instant()));
        assertEquals("requestType", ex.getField());
    }

    @Test
    void rejectsTicketWithNullLocationForPhysicalCategory() {
        InvalidTicketException ex = assertThrows(InvalidTicketException.class, () -> Ticket.create(
                "Broken projector",
                "No display output.",
                Category.CLASSROOM_EQUIPMENT,
                RequestType.INCIDENT,
                null,
                true,
                FIXED_CLOCK.instant()));
        assertEquals("location", ex.getField());
    }

    @Test
    void rejectsTicketWithBlankLocationForPhysicalCategory() {
        InvalidTicketException ex = assertThrows(InvalidTicketException.class, () -> Ticket.create(
                "Broken projector",
                "No display output.",
                Category.CLASSROOM_EQUIPMENT,
                RequestType.INCIDENT,
                "  ",
                true,
                FIXED_CLOCK.instant()));
        assertEquals("location", ex.getField());
    }

    @Test
    void rejectsTicketWithNullCreatedAt() {
        InvalidTicketException ex = assertThrows(InvalidTicketException.class, () -> Ticket.create(
                "VPN issue",
                "Cannot connect to campus VPN.",
                Category.NETWORK_WIFI,
                RequestType.INCIDENT,
                Ticket.REMOTE_LOCATION,
                false,
                null));
        assertEquals("createdAt", ex.getField());
    }

    /** SR-02: Account/Password defaults blank location to "Remote / Online". */
    @Test
    void defaultsLocationToRemoteOnlineForAccountPasswordCategory() {
        Ticket ticket = Ticket.create(
                "Password reset",
                "Locked out of institutional portal.",
                Category.ACCOUNT_PASSWORD,
                RequestType.SERVICE_REQUEST,
                "  ",
                false,
                FIXED_CLOCK.instant());

        assertEquals(Ticket.REMOTE_LOCATION, ticket.getLocation());
    }

    /** SR-02: Account/Password keeps an explicitly provided location instead of overwriting it. */
    @Test
    void keepsExplicitLocationForAccountPasswordCategory() {
        Ticket ticket = Ticket.create(
                "Password reset",
                "Walk-in account recovery request.",
                Category.ACCOUNT_PASSWORD,
                RequestType.SERVICE_REQUEST,
                "Building A, Office 102",
                false,
                FIXED_CLOCK.instant());

        assertEquals("Building A, Office 102", ticket.getLocation());
    }

    /** SR-03: valid input creates a ticket with unique ID, OPEN status, UNSET priority, and clock timestamp. */
    @Test
    void createsValidTicketWithUniqueIdOpenStatusUnsetPriorityAndClockTime() {
        Ticket first = Ticket.create(
                "  Projector no signal  ",
                "  HDMI port does not detect laptop.  ",
                Category.CLASSROOM_EQUIPMENT,
                RequestType.INCIDENT,
                "  Building B, Room 204  ",
                true,
                FIXED_CLOCK.instant());
        Ticket second = Ticket.create(
                "Projector no signal",
                "HDMI port does not detect laptop.",
                Category.CLASSROOM_EQUIPMENT,
                RequestType.INCIDENT,
                "Building B, Room 204",
                true,
                FIXED_CLOCK.instant());

        assertNotNull(first.getId());
        assertNotNull(second.getId());
        assertNotEquals(first.getId(), second.getId());
        assertEquals("Projector no signal", first.getTitle());
        assertEquals("HDMI port does not detect laptop.", first.getDescription());
        assertEquals("Building B, Room 204", first.getLocation());
        assertEquals(Category.CLASSROOM_EQUIPMENT, first.getCategory());
        assertEquals(RequestType.INCIDENT, first.getRequestType());
        assertTrue(first.isBlocksWorkflow());
        assertEquals(Status.OPEN, first.getStatus());
        assertEquals(Priority.UNSET, first.getPriority());
        assertEquals(FIXED_INSTANT, first.getCreatedAt());
        assertEquals(FIXED_INSTANT, first.getStatusChangedAt());
        assertEquals(0, first.getReopenCount());
    }
}
