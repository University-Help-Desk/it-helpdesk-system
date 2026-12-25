package edu.university.helpdesk.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import edu.university.helpdesk.TestcontainersConfiguration;
import edu.university.helpdesk.domain.Category;
import edu.university.helpdesk.domain.Priority;
import edu.university.helpdesk.domain.RequestType;
import edu.university.helpdesk.domain.Role;
import edu.university.helpdesk.domain.Status;
import edu.university.helpdesk.domain.Ticket;
import edu.university.helpdesk.persistence.TicketEntity;
import edu.university.helpdesk.persistence.TicketRepository;
import edu.university.helpdesk.persistence.UserEntity;
import edu.university.helpdesk.persistence.UserRepository;

/**
 * BL-23 (#23) / SR-01..SR-03: end-to-end web + security + service + PostgreSQL repository tests.
 * Verifies that invalid submissions return a field-level error and persist nothing,
 * client-supplied requesterId parameters are ignored, CSRF is enforced, and valid submissions
 * store a ticket under the authenticated CurrentUser.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class TicketCreationIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void unauthenticatedGetSubmitFormRedirectsToLogin() throws Exception {
        mockMvc.perform(get("/tickets/new"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void submitTicketFormRendersExpectedFieldsForAuthenticatedUser() throws Exception {
        mockMvc.perform(get("/tickets/new").with(user("requester1").roles("REQUESTER")))
                .andExpect(status().isOk())
                .andExpect(view().name("tickets/new"))
                .andExpect(content().string(containsString("Submit ticket")))
                .andExpect(content().string(containsString("CLASSROOM_EQUIPMENT")));
    }

    @Test
    void unknownCreatedQueryIdDoesNotShowSuccessBanner() throws Exception {
        mockMvc.perform(get("/tickets/new")
                        .param("created", UUID.randomUUID().toString())
                        .with(user("requester1").roles("REQUESTER")))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Ticket submitted successfully"))));
    }

    @Test
    void validSubmissionPersistsTicketUnderAuthenticatedRequester() throws Exception {
        long before = ticketRepository.count();

        MvcResult result = mockMvc.perform(post("/tickets")
                        .with(user("requester1").roles("REQUESTER"))
                        .with(csrf())
                        .param("title", "Projector no HDMI signal")
                        .param("description", "Blank screen when laptop is plugged in.")
                        .param("category", "CLASSROOM_EQUIPMENT")
                        .param("requestType", "INCIDENT")
                        .param("location", "Building B, Room 204")
                        .param("blocksWorkflow", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/tickets/new?created=*"))
                .andReturn();

        UUID createdId = extractCreatedId(result);
        assertThat(ticketRepository.count()).isEqualTo(before + 1);

        TicketEntity saved = ticketRepository.findById(createdId).orElseThrow();
        UserEntity requester = userRepository.findByName("requester1").orElseThrow();
        assertThat(saved.getTitle()).isEqualTo("Projector no HDMI signal");
        assertThat(saved.getCategory()).isEqualTo(Category.CLASSROOM_EQUIPMENT);
        assertThat(saved.getRequestType()).isEqualTo(RequestType.INCIDENT);
        assertThat(saved.getStatus()).isEqualTo(Status.OPEN);
        assertThat(saved.getPriority()).isEqualTo(Priority.UNSET);
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getRequesterId()).isEqualTo(requester.getId());
        assertThat(requester.getRole()).isEqualTo(Role.REQUESTER);

        mockMvc.perform(get("/tickets/new")
                        .param("created", createdId.toString())
                        .with(user("requester2").roles("REQUESTER")))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Ticket submitted successfully"))));
    }

    @Test
    void spoofedRequesterIdParameterIsIgnoredAndAuthenticatedUserIsUsed() throws Exception {
        UserEntity otherUser = userRepository.save(
                new UserEntity(UUID.randomUUID(), "requester2", Role.REQUESTER));

        MvcResult result = mockMvc.perform(post("/tickets")
                        .with(user("requester1").roles("REQUESTER"))
                        .with(csrf())
                        .param("requesterId", otherUser.getId().toString())
                        .param("title", "Keyboard keys stuck")
                        .param("description", "Several keys on lab PC do not respond.")
                        .param("category", "HARDWARE")
                        .param("requestType", "INCIDENT")
                        .param("location", "Lab 202"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/tickets/new?created=*"))
                .andReturn();

        UUID createdId = extractCreatedId(result);
        TicketEntity saved = ticketRepository.findById(createdId).orElseThrow();
        UserEntity requester1 = userRepository.findByName("requester1").orElseThrow();
        assertThat(saved.getRequesterId()).isEqualTo(requester1.getId());
        assertThat(saved.getRequesterId()).isNotEqualTo(otherUser.getId());
    }

    @Test
    void postWithoutCsrfTokenIsRejectedWith403AndPersistsNothing() throws Exception {
        long before = ticketRepository.count();

        mockMvc.perform(post("/tickets")
                        .with(user("requester1").roles("REQUESTER"))
                        .param("title", "No CSRF token")
                        .param("description", "Should be rejected by Spring Security.")
                        .param("category", "SOFTWARE")
                        .param("requestType", "INCIDENT")
                        .param("location", "Remote / Online"))
                .andExpect(status().isForbidden());

        assertThat(ticketRepository.count()).isEqualTo(before);
    }

    @Test
    void accountPasswordWithBlankLocationPersistsRemoteOnline() throws Exception {
        long before = ticketRepository.count();

        MvcResult result = mockMvc.perform(post("/tickets")
                        .with(user("requester1").roles("REQUESTER"))
                        .with(csrf())
                        .param("title", "Password reset")
                        .param("description", "Cannot log in to portal.")
                        .param("category", "ACCOUNT_PASSWORD")
                        .param("requestType", "SERVICE_REQUEST")
                        .param("location", "   "))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/tickets/new?created=*"))
                .andReturn();

        UUID createdId = extractCreatedId(result);
        assertThat(ticketRepository.count()).isEqualTo(before + 1);
        TicketEntity saved = ticketRepository.findById(createdId).orElseThrow();
        assertThat(saved.getLocation()).isEqualTo(Ticket.REMOTE_LOCATION);
    }

    @Test
    void blankTitleReturnsFieldErrorAndPersistsNothing() throws Exception {
        long before = ticketRepository.count();

        mockMvc.perform(post("/tickets")
                        .with(user("requester1").roles("REQUESTER"))
                        .with(csrf())
                        .param("title", "   ")
                        .param("description", "Valid description")
                        .param("category", "HARDWARE")
                        .param("requestType", "INCIDENT")
                        .param("location", "Lab 101"))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("tickets/new"))
                .andExpect(content().string(containsString("title")));

        assertThat(ticketRepository.count()).isEqualTo(before);
    }

    @Test
    void invalidCategoryReturnsFieldErrorAndPersistsNothing() throws Exception {
        long before = ticketRepository.count();

        mockMvc.perform(post("/tickets")
                        .with(user("requester1").roles("REQUESTER"))
                        .with(csrf())
                        .param("title", "Wi-Fi slow")
                        .param("description", "High latency in dorm.")
                        .param("category", "UNKNOWN_CATEGORY")
                        .param("requestType", "INCIDENT")
                        .param("location", "Dorm A"))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("tickets/new"))
                .andExpect(content().string(containsString("category")));

        assertThat(ticketRepository.count()).isEqualTo(before);
    }

    private static UUID extractCreatedId(MvcResult result) {
        String location = result.getResponse().getRedirectedUrl();
        assertThat(location).isNotNull().startsWith("/tickets/new?created=");
        return UUID.fromString(location.substring("/tickets/new?created=".length()));
    }
}
