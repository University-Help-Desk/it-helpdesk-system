package edu.university.helpdesk.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import edu.university.helpdesk.TestcontainersConfiguration;

/**
 * BL-35 (#35) / UR-01, NFR-04: verifies the shared UI shell, stylesheet access,
 * inline field-level validation errors on the Submit ticket form, and requester-scoped
 * "My tickets" listing.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class RequesterPagesIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void sharedStylesheetIsServedPublicly() throws Exception {
        mockMvc.perform(get("/css/app.css"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(".topbar")));
    }

    @Test
    void myTicketsShowsEmptyStateBeforeRequesterSubmitsAnyTicket() throws Exception {
        mockMvc.perform(get("/tickets").with(user("requester1").roles("REQUESTER")))
                .andExpect(status().isOk())
                .andExpect(view().name("tickets"))
                .andExpect(content().string(containsString("You have not submitted any tickets yet.")))
                .andExpect(content().string(not(containsString("Staff queue"))));
    }

    @Test
    void myTicketsListsOnlyAuthenticatedRequestersOwnTickets() throws Exception {
        mockMvc.perform(post("/tickets")
                        .with(user("requester1").roles("REQUESTER"))
                        .with(csrf())
                        .param("title", "Requester1 printer jam")
                        .param("description", "Paper jam in Library printer.")
                        .param("category", "HARDWARE")
                        .param("requestType", "INCIDENT")
                        .param("location", "Library Floor 1"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(post("/tickets")
                        .with(user("requester2").roles("REQUESTER"))
                        .with(csrf())
                        .param("title", "Requester2 VPN issue")
                        .param("description", "Cannot connect from home.")
                        .param("category", "NETWORK_WIFI")
                        .param("requestType", "INCIDENT")
                        .param("location", "Remote / Online"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/tickets").with(user("requester1").roles("REQUESTER")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Requester1 printer jam")))
                .andExpect(content().string(not(containsString("Requester2 VPN issue"))));

        mockMvc.perform(get("/tickets").with(user("requester2").roles("REQUESTER")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Requester2 VPN issue")))
                .andExpect(content().string(not(containsString("Requester1 printer jam"))));
    }

    @Test
    void invalidSubmissionShowsInlineFieldErrorNextToInvalidInput() throws Exception {
        mockMvc.perform(post("/tickets")
                        .with(user("requester1").roles("REQUESTER"))
                        .with(csrf())
                        .param("title", "   ")
                        .param("description", "Valid description")
                        .param("category", "SOFTWARE")
                        .param("requestType", "INCIDENT")
                        .param("location", "Lab 2"))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("tickets/new"))
                .andExpect(content().string(containsString("class=\"field-error\"")))
                .andExpect(content().string(containsString("aria-invalid=\"true\"")))
                .andExpect(content().string(containsString("title must not be blank")));
    }

    @Test
    void homePageShowsSignOutForSignedInRequesterAndSignInForAnonymousVisitor() throws Exception {
        mockMvc.perform(get("/").with(user("requester1").roles("REQUESTER")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Sign out")))
                .andExpect(content().string(containsString("requester1")))
                .andExpect(content().string(not(containsString("Sign in"))));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Sign in")))
                .andExpect(content().string(not(containsString("Sign out"))));
    }

    @Test
    void staffNavigationLinkIsVisibleToTechniciansAndManagers() throws Exception {
        mockMvc.perform(get("/tickets").with(user("tech1").roles("TECHNICIAN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Staff queue")));

        mockMvc.perform(get("/").with(user("manager1").roles("MANAGER")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Staff queue")))
                .andExpect(content().string(containsString("Sign out")));
    }
}
