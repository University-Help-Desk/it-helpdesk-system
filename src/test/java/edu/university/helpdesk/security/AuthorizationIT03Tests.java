package edu.university.helpdesk.security;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.university.helpdesk.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

/**
 * IT-03 (BL-25, #25, SR-16 / NFR-03): unauthenticated requests are redirected to the login page
 * and a user with the wrong role gets 403. Credentials are the synthetic seed users.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class AuthorizationIT03Tests {

	private static final String SEED_PASSWORD = "helpdesk-demo-only";

	@Autowired
	private MockMvc mockMvc;

	@Test
	void unauthenticatedRequestToProtectedPageRedirectsToLogin() throws Exception {
		mockMvc.perform(get("/tickets"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/login"));
	}

	@Test
	void unauthenticatedRequestToStaffPageRedirectsToLogin() throws Exception {
		mockMvc.perform(get("/staff/queue"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/login"));
	}

	@Test
	void requesterIsForbiddenFromStaffQueue() throws Exception {
		mockMvc.perform(get("/staff/queue").with(user("requester1").roles("REQUESTER")))
			.andExpect(status().isForbidden());
	}

	@Test
	void technicianMayOpenStaffQueue() throws Exception {
		mockMvc.perform(get("/staff/queue").with(user("tech1").roles("TECHNICIAN")))
			.andExpect(status().isOk());
	}

	@Test
	void managerMayOpenStaffQueue() throws Exception {
		mockMvc.perform(get("/staff/queue").with(user("manager1").roles("MANAGER")))
			.andExpect(status().isOk());
	}

	@Test
	void everyRoleMayOpenOwnTicketsPage() throws Exception {
		for (String role : new String[] {"REQUESTER", "TECHNICIAN", "MANAGER"}) {
			mockMvc.perform(get("/tickets").with(user("someone").roles(role)))
				.andExpect(status().isOk());
		}
	}

	@Test
	void loginPageIsPublic() throws Exception {
		mockMvc.perform(get("/login")).andExpect(status().isOk());
	}

	@Test
	void seededUserCanLogInWithTheFormAndIsSentToTickets() throws Exception {
		mockMvc.perform(post("/login").with(csrf())
				.param("username", "requester1").param("password", SEED_PASSWORD))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/tickets"));
	}

	@Test
	void wrongPasswordIsRejectedAndSentBackToLogin() throws Exception {
		mockMvc.perform(post("/login").with(csrf())
				.param("username", "requester1").param("password", "not-the-password"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/login?error"));
	}

	@Test
	void unknownUserIsRejectedAndSentBackToLogin() throws Exception {
		mockMvc.perform(post("/login").with(csrf())
				.param("username", "nobody").param("password", SEED_PASSWORD))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/login?error"));
	}

	@Test
	void loginWithoutCsrfTokenIsRejected() throws Exception {
		mockMvc.perform(post("/login")
				.param("username", "requester1").param("password", SEED_PASSWORD))
			.andExpect(status().isForbidden());
	}

	@Test
	void healthEndpointStaysPublic() throws Exception {
		mockMvc.perform(get("/actuator/health")).andExpect(status().isOk());
	}

}
