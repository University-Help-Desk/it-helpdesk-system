package edu.university.helpdesk.application;

import edu.university.helpdesk.domain.Category;
import edu.university.helpdesk.domain.RequestType;

/**
 * Input data for creating a new ticket (SR-01..SR-03, #23).
 */
public record CreateTicketCommand(
        String title,
        String description,
        Category category,
        RequestType requestType,
        String location,
        boolean blocksWorkflow) {
}
