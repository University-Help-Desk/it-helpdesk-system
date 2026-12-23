package edu.university.helpdesk.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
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
 * BL-23 (#23) / SR-01..SR-03: end-to-end web + service + PostgreSQL repository tests.
 * Verifies that invalid submissions return a field-level error and persist nothing,
 * and valid submissions store a ticket with unique ID, OPEN status, UNSET priority and timestamp.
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

    private UserEntity requester;

    @BeforeEach
    void setUp() {
        requester = userRepository.save(new UserEntity(UUID.randomUUID(), "Synthetic Requester", Role.REQUESTER));
    }

    @Test
    void submitTicketFormRendersExpectedFields() throws Exception {
        mockMvc.perform(get("/tickets/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("tickets/new"))
                .andExpect(content().string(containsString("Submit ticket")))
                .andExpect(content().string(containsString("CLASSROOM_EQUIPMENT")));
    }

    @Test
    void validSubmissionPersistsTicketInDatabase() throws Exception {
        long before = ticketRepository.count();

        mockMvc.perform(post("/tickets")
                        .param("title", "Projector no HDMI signal")
                        .param("description", "Blank screen when laptop is plugged in.")
                        .param("category", "CLASSROOM_EQUIPMENT")
                        .param("requestType", "INCIDENT")
                        .param("location", "Building B, Room 204")
                        .param("blocksWorkflow", "true")
                        .param("requesterId", requester.getId().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/tickets/new?created=*"));

        List<TicketEntity> all = ticketRepository.findAll();
        assertThat(all).hasSize((int) before + 1);
        TicketEntity saved = all.get(all.size() - 1);
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getTitle()).isEqualTo("Projector no HDMI signal");
        assertThat(saved.getCategory()).isEqualTo(Category.CLASSROOM_EQUIPMENT);
        assertThat(saved.getRequestType()).isEqualTo(RequestType.INCIDENT);
        assertThat(saved.getStatus()).isEqualTo(Status.OPEN);
        assertThat(saved.getPriority()).isEqualTo(Priority.UNSET);
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getRequesterId()).isEqualTo(requester.getId());
    }

    @Test
    void accountPasswordWithBlankLocationPersistsRemoteOnline() throws Exception {
        long before = ticketRepository.count();

        mockMvc.perform(post("/tickets")
                        .param("title", "Password reset")
                        .param("description", "Cannot log in to portal.")
                        .param("category", "ACCOUNT_PASSWORD")
                        .param("requestType", "SERVICE_REQUEST")
                        .param("location", "   ")
                        .param("requesterId", requester.getId().toString()))
                .andExpect(status().is3xxRedirection());

        assertThat(ticketRepository.count()).isEqualTo(before + 1);
        TicketEntity saved = ticketRepository.findAll().get((int) before);
        assertThat(saved.getLocation()).isEqualTo(Ticket.REMOTE_LOCATION);
    }

    @Test
    void blankTitleReturnsFieldErrorAndPersistsNothing() throws Exception {
        long before = ticketRepository.count();

        mockMvc.perform(post("/tickets")
                        .param("title", "   ")
                        .param("description", "Valid description")
                        .param("category", "HARDWARE")
                        .param("requestType", "INCIDENT")
                        .param("location", "Lab 101")
                        .param("requesterId", requester.getId().toString()))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("tickets/new"))
                .andExpect(content().string(containsString("title")));

        assertThat(ticketRepository.count()).isEqualTo(before);
    }

    @Test
    void invalidCategoryReturnsFieldErrorAndPersistsNothing() throws Exception {
        long before = ticketRepository.count();

        mockMvc.perform(post("/tickets")
                        .param("title", "Wi-Fi slow")
                        .param("description", "High latency in dorm.")
                        .param("category", "UNKNOWN_CATEGORY")
                        .param("requestType", "INCIDENT")
                        .param("location", "Dorm A")
                        .param("requesterId", requester.getId().toString()))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("tickets/new"))
                .andExpect(content().string(containsString("category")));

        assertThat(ticketRepository.count()).isEqualTo(before);
    }
}
