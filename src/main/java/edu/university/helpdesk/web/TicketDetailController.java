package edu.university.helpdesk.web;

import java.util.UUID;
import java.util.function.Consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import edu.university.helpdesk.application.CurrentUser;
import edu.university.helpdesk.application.TicketDetails;
import edu.university.helpdesk.application.TicketNotFoundException;
import edu.university.helpdesk.application.TicketQueryService;
import edu.university.helpdesk.application.TicketRef;
import edu.university.helpdesk.application.TicketService;
import edu.university.helpdesk.domain.CancellationReason;
import edu.university.helpdesk.domain.InvalidTicketException;
import edu.university.helpdesk.domain.InvalidTransitionException;
import edu.university.helpdesk.domain.Status;
import edu.university.helpdesk.security.AuthorityRoleMapping;
import jakarta.servlet.http.HttpServletResponse;

/**
 * BL-34 (#34) / UR-01, UR-05: one ticket with its history, and the actions of its requester.
 * A ticket that the user may not see gives the same 404 page as a missing one, also for the actions.
 * The rules stay in the domain (ADR-001); log lines contain ids and error codes only (#51).
 */
@Controller
@RequestMapping("/tickets/{id}")
class TicketDetailController {

    private static final Logger log = LoggerFactory.getLogger(TicketDetailController.class);

    private final TicketQueryService queries;
    private final TicketService service;

    TicketDetailController(TicketQueryService queries, TicketService service) {
        this.queries = queries;
        this.service = service;
    }

    @GetMapping
    String showTicket(@PathVariable UUID id, Authentication authentication, Model model,
            HttpServletResponse response) {
        try {
            TicketDetails details = queries.viewTicket(id, AuthorityRoleMapping.toCurrentUser(authentication));
            model.addAttribute("ticket", details.ticket());
            model.addAttribute("createdAt", TicketHistoryRow.format(details.ticket().getCreatedAt()));
            model.addAttribute("requesterName", details.userNames().get(details.ticket().getRequesterId()));
            model.addAttribute("assigneeName", details.userNames().get(details.ticket().getAssigneeId()));
            model.addAttribute("history", TicketHistoryRow.of(details));
            model.addAttribute("cancellationReasons", CancellationReason.values());
            return "tickets/detail";
        } catch (TicketNotFoundException ex) {
            return notFound(id, response);
        }
    }

    @PostMapping("/status")
    String changeStatus(@PathVariable UUID id, @RequestParam long version, @RequestParam Status target,
            Authentication authentication, RedirectAttributes redirect, HttpServletResponse response) {
        return perform("status", id, authentication, redirect, response,
                user -> service.changeStatus(new TicketRef(id, version), target, user));
    }

    @PostMapping("/cancel")
    String cancel(@PathVariable UUID id, @RequestParam long version, @RequestParam CancellationReason reason,
            @RequestParam(required = false) String explanation,
            Authentication authentication, RedirectAttributes redirect, HttpServletResponse response) {
        return perform("cancel", id, authentication, redirect, response,
                user -> service.cancel(new TicketRef(id, version), reason, explanation, user));
    }

    private String perform(String name, UUID id, Authentication authentication, RedirectAttributes redirect,
            HttpServletResponse response, Consumer<CurrentUser> action) {
        CurrentUser user = AuthorityRoleMapping.toCurrentUser(authentication);
        try {
            queries.viewTicket(id, user);
            action.accept(user);
            log.info("ticket action={} ticketId={}", name, id);
            redirect.addFlashAttribute("actionSuccess", "The ticket was updated.");
        } catch (TicketNotFoundException ex) {
            return notFound(id, response);
        } catch (InvalidTransitionException ex) {
            log.warn("ticket action={} rejected ticketId={} code={}", name, id, ex.getCode());
            redirect.addFlashAttribute("actionError", ex.getMessage() + adviceFor(ex.getCode(), id));
        } catch (InvalidTicketException ex) {
            log.warn("ticket action={} rejected ticketId={} field={}", name, id, ex.getField());
            redirect.addFlashAttribute("actionError", ex.getMessage());
        }
        return "redirect:/tickets/" + id;
    }

    /** FS-01 E-04, E-05: the user is told to open a new ticket that names the old one. */
    private static String adviceFor(String code, UUID id) {
        return code.equals("E-04") || code.equals("E-05")
                ? ". Please submit a new ticket and mention ticket " + id + "."
                : "";
    }

    private static String notFound(UUID id, HttpServletResponse response) {
        log.warn("ticket not available ticketId={}", id);
        response.setStatus(HttpStatus.NOT_FOUND.value());
        return "tickets/not-found";
    }
}
