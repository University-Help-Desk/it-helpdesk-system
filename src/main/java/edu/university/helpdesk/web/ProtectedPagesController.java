package edu.university.helpdesk.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Minimal protected surfaces (BL-25). They exist so that authentication and role access can be
 * exercised end to end until the ticket pages arrive with the persistence work.
 */
@Controller
class ProtectedPagesController {

	@GetMapping("/tickets")
	String tickets() {
		return "tickets";
	}

	@GetMapping("/staff/queue")
	String staffQueue() {
		return "staff-queue";
	}

}
