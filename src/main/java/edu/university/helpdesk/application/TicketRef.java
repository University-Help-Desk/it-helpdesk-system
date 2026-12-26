package edu.university.helpdesk.application;

import java.util.UUID;

/**
 * A ticket as the user saw it: its id and the version that was on the page (ADR-003).
 * An action on an older version is rejected.
 */
public record TicketRef(UUID id, long version) {
}
