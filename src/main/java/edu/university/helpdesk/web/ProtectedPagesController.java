package edu.university.helpdesk.web;

import edu.university.helpdesk.application.CurrentUser;
import edu.university.helpdesk.security.AuthorityRoleMapping;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Minimal protected surfaces (BL-25). They exist so that authentication and role access can be
 * exercised end to end until the ticket pages arrive with the persistence work. The web layer only
 * passes the current user and role on; it decides no business rule.
 */
@Controller
class ProtectedPagesController {

	@GetMapping("/tickets")
	String tickets(Authentication authentication, Model model) {
		addCurrentUser(authentication, model);
		return "tickets";
	}

	@GetMapping("/staff/queue")
	String staffQueue(Authentication authentication, Model model) {
		addCurrentUser(authentication, model);
		return "staff-queue";
	}

	private static void addCurrentUser(Authentication authentication, Model model) {
		CurrentUser user = AuthorityRoleMapping.toCurrentUser(authentication);
		model.addAttribute("username", user.username());
		model.addAttribute("role", user.role());
	}

}
