package edu.university.helpdesk.web;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import edu.university.helpdesk.application.CreateTicketCommand;
import edu.university.helpdesk.application.CurrentUser;
import edu.university.helpdesk.application.TicketCreationService;
import edu.university.helpdesk.application.TicketVisibilityPolicy;
import edu.university.helpdesk.domain.Category;
import edu.university.helpdesk.domain.InvalidTicketException;
import edu.university.helpdesk.domain.RequestType;
import edu.university.helpdesk.domain.Ticket;
import edu.university.helpdesk.persistence.TicketEntity;
import edu.university.helpdesk.persistence.TicketRepository;
import edu.university.helpdesk.persistence.UserEntity;
import edu.university.helpdesk.persistence.UserRepository;
import edu.university.helpdesk.security.AuthorityRoleMapping;
import jakarta.servlet.http.HttpServletResponse;

/**
 * BL-23 (#23): Thymeleaf "Submit ticket" form controller wired to the authenticated
 * {@link CurrentUser} (#25 / SR-16). Any authenticated role (including staff experiencing
 * an IT issue) may submit a ticket under their own account.
 */
@Controller
@RequestMapping("/tickets")
class TicketSubmissionController {

    private final TicketCreationService ticketCreationService;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final TicketVisibilityPolicy visibilityPolicy;

    TicketSubmissionController(
            TicketCreationService ticketCreationService,
            TicketRepository ticketRepository,
            UserRepository userRepository,
            TicketVisibilityPolicy visibilityPolicy) {
        this.ticketCreationService = ticketCreationService;
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.visibilityPolicy = visibilityPolicy;
    }

    @GetMapping("/new")
    String showSubmitForm(
            Authentication authentication,
            @RequestParam(name = "created", required = false) UUID createdId,
            Model model) {
        addCurrentUser(authentication, model);
        populateReferenceData(model);
        model.addAttribute("form", new SubmitTicketForm());
        if (createdId != null && canViewCreatedTicket(authentication, createdId)) {
            model.addAttribute("createdTicketId", createdId);
        }
        return "tickets/new";
    }

    @PostMapping
    String submitTicket(
            Authentication authentication,
            @ModelAttribute("form") SubmitTicketForm form,
            Model model,
            HttpServletResponse response) {
        try {
            CurrentUser currentUser = AuthorityRoleMapping.toCurrentUser(authentication);
            Category category = parseCategory(form.getCategory());
            RequestType requestType = parseRequestType(form.getRequestType());

            Ticket created = ticketCreationService.createTicketFor(
                    new CreateTicketCommand(
                            form.getTitle(),
                            form.getDescription(),
                            category,
                            requestType,
                            form.getLocation(),
                            form.isBlocksWorkflow()),
                    currentUser);

            return "redirect:/tickets/new?created=" + created.getId();
        } catch (InvalidTicketException ex) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            addCurrentUser(authentication, model);
            populateReferenceData(model);
            model.addAttribute("errorField", ex.getField());
            model.addAttribute("errorMessage", ex.getMessage());
            return "tickets/new";
        }
    }

    private static void addCurrentUser(Authentication authentication, Model model) {
        CurrentUser user = AuthorityRoleMapping.toCurrentUser(authentication);
        model.addAttribute("username", user.username());
        model.addAttribute("role", user.role());
    }

    private boolean canViewCreatedTicket(Authentication authentication, UUID ticketId) {
        CurrentUser currentUser = AuthorityRoleMapping.toCurrentUser(authentication);
        TicketEntity ticket = ticketRepository.findById(ticketId).orElse(null);
        if (ticket == null) {
            return false;
        }
        String requesterUsername = userRepository.findById(ticket.getRequesterId())
                .map(UserEntity::getName)
                .orElse("");
        return visibilityPolicy.canView(currentUser, requesterUsername);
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
}
