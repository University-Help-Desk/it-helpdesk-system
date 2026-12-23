package edu.university.helpdesk.web;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import edu.university.helpdesk.application.CreateTicketCommand;
import edu.university.helpdesk.application.TicketCreationService;
import edu.university.helpdesk.domain.Category;
import edu.university.helpdesk.domain.InvalidTicketException;
import edu.university.helpdesk.domain.RequestType;
import edu.university.helpdesk.domain.Role;
import edu.university.helpdesk.domain.Ticket;
import edu.university.helpdesk.persistence.UserEntity;
import edu.university.helpdesk.persistence.UserRepository;
import jakarta.servlet.http.HttpServletResponse;

/**
 * BL-23 (#23): simple Thymeleaf "Submit ticket" form controller.
 * Until authentication (#25) is merged, uses the submitted requesterId or
 * falls back to the first seeded REQUESTER user in the database.
 */
@Controller
@RequestMapping("/tickets")
class TicketSubmissionController {

    private final TicketCreationService ticketCreationService;
    private final UserRepository userRepository;

    TicketSubmissionController(
            TicketCreationService ticketCreationService,
            UserRepository userRepository) {
        this.ticketCreationService = ticketCreationService;
        this.userRepository = userRepository;
    }

    @GetMapping("/new")
    String showSubmitForm(
            @RequestParam(name = "created", required = false) UUID createdId,
            Model model) {
        populateReferenceData(model);
        model.addAttribute("form", new SubmitTicketForm());
        if (createdId != null) {
            model.addAttribute("createdTicketId", createdId);
        }
        return "tickets/new";
    }

    @PostMapping
    String submitTicket(
            @ModelAttribute("form") SubmitTicketForm form,
            Model model,
            HttpServletResponse response) {
        try {
            Category category = parseCategory(form.getCategory());
            RequestType requestType = parseRequestType(form.getRequestType());
            UUID requesterId = resolveRequesterId(form.getRequesterId());

            Ticket created = ticketCreationService.createTicket(
                    new CreateTicketCommand(
                            form.getTitle(),
                            form.getDescription(),
                            category,
                            requestType,
                            form.getLocation(),
                            form.isBlocksWorkflow()),
                    requesterId);

            return "redirect:/tickets/new?created=" + created.getId();
        } catch (InvalidTicketException ex) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            populateReferenceData(model);
            model.addAttribute("errorField", ex.getField());
            model.addAttribute("errorMessage", ex.getMessage());
            return "tickets/new";
        }
    }

    private void populateReferenceData(Model model) {
        model.addAttribute("categories", Category.values());
        model.addAttribute("requestTypes", RequestType.values());
        model.addAttribute("remoteLocation", Ticket.REMOTE_LOCATION);
    }

    private static Category parseCategory(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new InvalidTicketException("category", "category must not be blank");
        }
        try {
            return Category.valueOf(raw.trim());
        } catch (IllegalArgumentException ex) {
            throw new InvalidTicketException("category", "Unknown category: " + raw);
        }
    }

    private static RequestType parseRequestType(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new InvalidTicketException("requestType", "requestType must not be blank");
        }
        try {
            return RequestType.valueOf(raw.trim());
        } catch (IllegalArgumentException ex) {
            throw new InvalidTicketException("requestType", "Unknown request type: " + raw);
        }
    }

    private UUID resolveRequesterId(UUID explicitRequesterId) {
        if (explicitRequesterId != null) {
            return explicitRequesterId;
        }
        return userRepository.findFirstByRole(Role.REQUESTER)
                .map(UserEntity::getId)
                .orElse(null);
    }
}
