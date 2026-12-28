package edu.university.helpdesk.web;

import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import edu.university.helpdesk.application.CurrentUser;
import edu.university.helpdesk.application.DashboardService;
import edu.university.helpdesk.application.StaffQueryService;
import edu.university.helpdesk.application.TicketNotFoundException;
import edu.university.helpdesk.application.TicketRef;
import edu.university.helpdesk.application.TicketService;
import edu.university.helpdesk.domain.DashboardCounts;
import edu.university.helpdesk.domain.InvalidTicketException;
import edu.university.helpdesk.domain.InvalidTransitionException;
import edu.university.helpdesk.domain.Priority;
import edu.university.helpdesk.domain.Role;
import edu.university.helpdesk.domain.Status;
import edu.university.helpdesk.security.AuthorityRoleMapping;

/**
 * BL-42 (#36) / UR-03, UR-04, UR-07: Technician queue & permitted actions, and Manager dashboard.
 * All business rules stay in the domain and services (ADR-001); safe logging logs only IDs and error codes (#51).
 */
@Controller
class StaffQueueController {

    private static final Logger log = LoggerFactory.getLogger(StaffQueueController.class);
    private static final List<Priority> ASSIGNABLE_PRIORITIES =
            List.of(Priority.LOW, Priority.MEDIUM, Priority.HIGH, Priority.CRITICAL);

    private final StaffQueryService staffQueryService;
    private final TicketService ticketService;
    private final DashboardService dashboardService;

    StaffQueueController(
            StaffQueryService staffQueryService,
            TicketService ticketService,
            DashboardService dashboardService) {
        this.staffQueryService = staffQueryService;
        this.ticketService = ticketService;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/staff/queue")
    String staffQueue(Authentication authentication, Model model) {
        CurrentUser user = AuthorityRoleMapping.toCurrentUser(authentication);
        model.addAttribute("technicians", staffQueryService.listTechnicianUsernames());
        model.addAttribute("assignablePriorities", ASSIGNABLE_PRIORITIES);
        if (user.role() == Role.MANAGER) {
            model.addAttribute("allTickets", staffQueryService.listAllTickets());
        } else {
            model.addAttribute("assignedTickets", staffQueryService.listAssignedTickets(user));
            model.addAttribute("unassignedTickets", staffQueryService.listUnassignedOpenTickets());
        }
        return "staff-queue";
    }

    @GetMapping("/manager/dashboard")
    String managerDashboard(Authentication authentication, Model model) {
        CurrentUser user = AuthorityRoleMapping.toCurrentUser(authentication);
        DashboardCounts counts = dashboardService.countsFor(user);
        model.addAttribute("counts", counts);
        return "manager-dashboard";
    }

    @PostMapping("/staff/tickets/{id}/assign")
    String assignTicket(
            @PathVariable UUID id,
            @RequestParam long version,
            @RequestParam String technician,
            @RequestParam(required = false) String reason,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        CurrentUser actor = AuthorityRoleMapping.toCurrentUser(authentication);
        try {
            ticketService.assign(new TicketRef(id, version), technician, reason, actor);
            log.info("staff action=assign ticketId={}", id);
            redirectAttributes.addFlashAttribute("actionSuccess", "Ticket assigned successfully.");
        } catch (InvalidTransitionException ex) {
            log.warn("staff action=assign rejected ticketId={} code={}", id, ex.getCode());
            redirectAttributes.addFlashAttribute("actionError", ex.getMessage());
        } catch (InvalidTicketException ex) {
            log.warn("staff action=assign rejected ticketId={} field={}", id, ex.getField());
            redirectAttributes.addFlashAttribute("actionError", ex.getMessage());
        } catch (TicketNotFoundException ex) {
            log.warn("staff action=assign not-found ticketId={}", id);
            redirectAttributes.addFlashAttribute("actionError", ex.getMessage());
        }
        return "redirect:/staff/queue";
    }

    @PostMapping("/staff/tickets/{id}/status")
    String changeStatus(
            @PathVariable UUID id,
            @RequestParam long version,
            @RequestParam Status target,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        CurrentUser actor = AuthorityRoleMapping.toCurrentUser(authentication);
        try {
            ticketService.changeStatus(new TicketRef(id, version), target, actor);
            log.info("staff action=status ticketId={} target={}", id, target);
            redirectAttributes.addFlashAttribute("actionSuccess", "Ticket status updated to " + target + ".");
        } catch (InvalidTransitionException ex) {
            log.warn("staff action=status rejected ticketId={} code={}", id, ex.getCode());
            redirectAttributes.addFlashAttribute("actionError", ex.getMessage());
        } catch (InvalidTicketException ex) {
            log.warn("staff action=status rejected ticketId={} field={}", id, ex.getField());
            redirectAttributes.addFlashAttribute("actionError", ex.getMessage());
        } catch (TicketNotFoundException ex) {
            log.warn("staff action=status not-found ticketId={}", id);
            redirectAttributes.addFlashAttribute("actionError", ex.getMessage());
        }
        return "redirect:/staff/queue";
    }

    @PostMapping("/staff/tickets/{id}/resolve")
    String resolveTicket(
            @PathVariable UUID id,
            @RequestParam long version,
            @RequestParam(required = false) String note,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        CurrentUser actor = AuthorityRoleMapping.toCurrentUser(authentication);
        try {
            ticketService.resolve(new TicketRef(id, version), note, actor);
            log.info("staff action=resolve ticketId={}", id);
            redirectAttributes.addFlashAttribute("actionSuccess", "Ticket resolved.");
        } catch (InvalidTransitionException ex) {
            log.warn("staff action=resolve rejected ticketId={} code={}", id, ex.getCode());
            redirectAttributes.addFlashAttribute("actionError", ex.getMessage());
        } catch (InvalidTicketException ex) {
            log.warn("staff action=resolve rejected ticketId={} field={}", id, ex.getField());
            redirectAttributes.addFlashAttribute("actionError", ex.getMessage());
        } catch (TicketNotFoundException ex) {
            log.warn("staff action=resolve not-found ticketId={}", id);
            redirectAttributes.addFlashAttribute("actionError", ex.getMessage());
        }
        return "redirect:/staff/queue";
    }

    @PostMapping("/staff/tickets/{id}/priority")
    String changePriority(
            @PathVariable UUID id,
            @RequestParam long version,
            @RequestParam Priority priority,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        CurrentUser actor = AuthorityRoleMapping.toCurrentUser(authentication);
        try {
            ticketService.changePriority(new TicketRef(id, version), priority, actor);
            log.info("staff action=priority ticketId={} priority={}", id, priority);
            redirectAttributes.addFlashAttribute("actionSuccess", "Ticket priority updated to " + priority + ".");
        } catch (InvalidTransitionException ex) {
            log.warn("staff action=priority rejected ticketId={} code={}", id, ex.getCode());
            redirectAttributes.addFlashAttribute("actionError", ex.getMessage());
        } catch (InvalidTicketException ex) {
            log.warn("staff action=priority rejected ticketId={} field={}", id, ex.getField());
            redirectAttributes.addFlashAttribute("actionError", ex.getMessage());
        } catch (TicketNotFoundException ex) {
            log.warn("staff action=priority not-found ticketId={}", id);
            redirectAttributes.addFlashAttribute("actionError", ex.getMessage());
        }
        return "redirect:/staff/queue";
    }
}
