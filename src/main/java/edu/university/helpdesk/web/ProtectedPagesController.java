package edu.university.helpdesk.web;

import edu.university.helpdesk.application.CurrentUser;
import edu.university.helpdesk.application.TicketQueryService;
import edu.university.helpdesk.security.AuthorityRoleMapping;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Protected requester and staff pages (BL-25, BL-35). The web layer passes the authenticated user
 * and service query results to Thymeleaf templates without deciding business rules (ADR-001).
 */
@Controller
class ProtectedPagesController {

	private final TicketQueryService ticketQueryService;

	ProtectedPagesController(TicketQueryService ticketQueryService) {
		this.ticketQueryService = ticketQueryService;
	}

	@GetMapping("/tickets")
	String tickets(Authentication authentication, Model model) {
		CurrentUser user = addCurrentUser(authentication, model);
		model.addAttribute("tickets", ticketQueryService.listOwnTickets(user));
		return "tickets";
	}

	@GetMapping("/staff/queue")
	String staffQueue(Authentication authentication, Model model) {
		addCurrentUser(authentication, model);
		return "staff-queue";
	}

	private static CurrentUser addCurrentUser(Authentication authentication, Model model) {
		CurrentUser user = AuthorityRoleMapping.toCurrentUser(authentication);
		model.addAttribute("username", user.username());
		model.addAttribute("role", user.role());
		return user;
	}

}
