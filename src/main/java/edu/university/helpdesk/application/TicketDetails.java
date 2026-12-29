package edu.university.helpdesk.application;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import edu.university.helpdesk.domain.AuditEntry;
import edu.university.helpdesk.persistence.TicketEntity;

/**
 * One ticket with its history, oldest entry first (#34).
 *
 * @param userNames names of the users that the ticket and its history mention
 */
public record TicketDetails(TicketEntity ticket, List<AuditEntry> history, Map<UUID, String> userNames) {
}
