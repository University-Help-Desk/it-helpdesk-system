package edu.university.helpdesk.web;

import static edu.university.helpdesk.TestUsers.current;
import static edu.university.helpdesk.TestUsers.signedIn;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import edu.university.helpdesk.TestcontainersConfiguration;
import edu.university.helpdesk.application.CreateTicketCommand;
import edu.university.helpdesk.application.CurrentUser;
import edu.university.helpdesk.application.TicketCreationService;
import edu.university.helpdesk.application.TicketRef;
import edu.university.helpdesk.application.TicketService;
import edu.university.helpdesk.domain.Category;
import edu.university.helpdesk.domain.RequestType;
import edu.university.helpdesk.domain.Role;
import edu.university.helpdesk.domain.Status;
import edu.university.helpdesk.persistence.TicketEntity;
import edu.university.helpdesk.persistence.TicketRepository;

/** BL-34 (#34) / UR-01, UR-05, SR-16: ticket page with history, access to it, and the requester's actions. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class TicketDetailIntegrationTests {

    private static final CurrentUser OWNER = current("requester1", Role.REQUESTER);
    private static final CurrentUser TECH = current("tech1", Role.TECHNICIAN);
    private static final CurrentUser MANAGER = current("manager1", Role.MANAGER);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TicketCreationService creation;

    @Autowired
    private TicketService service;

    @Autowired
    private TicketRepository tickets;

    private UUID id;

    @BeforeEach
    void createTicket() {
        id = creation.createTicketFor(new CreateTicketCommand("Scanner is offline", "It worked yesterday.",
                Category.HARDWARE, RequestType.INCIDENT, "Library", false), OWNER).getId();
    }

    @Test
    void requesterOpensOwnTicketFromTheListAndSeesStateAndHistory() throws Exception {
        resolve("Network cable replaced");

        mockMvc.perform(get("/tickets").with(signedIn("requester1", "REQUESTER")))
                .andExpect(content().string(containsString("href=\"/tickets/" + id + "\"")));
        mockMvc.perform(get("/tickets/" + id).with(signedIn("requester1", "REQUESTER")))
                .andExpect(status().isOk())
                .andExpect(view().name("tickets/detail"))
                .andExpect(content().string(containsString("Scanner is offline")))
                .andExpect(content().string(containsString("data-field=\"status\">RESOLVED<")))
                .andExpect(content().string(containsString("Ticket submitted")))
                .andExpect(content().string(containsString("Assigned to tech1")))
                .andExpect(content().string(containsString("Status: IN_PROGRESS → RESOLVED")))
                .andExpect(content().string(containsString("Network cable replaced")));
    }

    @Test
    void ticketOfAnotherRequesterLooksLikeAMissingTicket() throws Exception {
        for (UUID ticketId : new UUID[] {id, UUID.randomUUID()}) {
            mockMvc.perform(get("/tickets/" + ticketId).with(signedIn("requester2", "REQUESTER")))
                    .andExpect(status().isNotFound())
                    .andExpect(view().name("tickets/not-found"))
                    .andExpect(content().string(not(containsString("Scanner is offline"))));
            mockMvc.perform(post("/tickets/" + ticketId + "/cancel").with(csrf())
                            .with(signedIn("requester2", "REQUESTER"))
                            .param("version", "0").param("reason", "NO_LONGER_NEEDED"))
                    .andExpect(status().isNotFound())
                    .andExpect(view().name("tickets/not-found"));
        }
        assertEquals(Status.OPEN, row().getStatus());
    }

    @Test
    void anonymousVisitorIsSentToTheLogin() throws Exception {
        mockMvc.perform(get("/tickets/" + id)).andExpect(status().is3xxRedirection());
    }

    @Test
    void technicianOpensTheTicketButGetsNoRequesterActions() throws Exception {
        mockMvc.perform(get("/tickets/" + id).with(signedIn("tech1", "TECHNICIAN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("It worked yesterday.")))
                .andExpect(content().string(not(containsString("Cancel ticket"))));
    }

    @Test
    void requesterConfirmsAndReopensUntilTheLimit() throws Exception {
        for (int i = 0; i < 2; i++) {
            resolve("Attempt " + i);
            postStatus("CLOSED").andExpect(redirectedUrl("/tickets/" + id));
            assertEquals(Status.CLOSED, row().getStatus());
            postStatus("ASSIGNED").andExpect(flash().attributeExists("actionSuccess"));
            assertEquals(Status.ASSIGNED, row().getStatus());
        }
        resolve("Attempt 3");

        postStatus("ASSIGNED")
                .andExpect(flash().attribute("actionError", containsString("E-05")))
                .andExpect(flash().attribute("actionError", containsString("mention ticket " + id)));

        assertEquals(Status.RESOLVED, row().getStatus());
        assertEquals(2, row().getReopenCount());
    }

    @Test
    void requesterAnswersAQuestion() throws Exception {
        TicketRef ref = service.assign(ref(), "tech1", null, MANAGER);
        ref = service.changeStatus(ref, Status.IN_PROGRESS, TECH);
        service.changeStatus(ref, Status.WAITING_FOR_REQUESTER, TECH);

        postStatus("IN_PROGRESS").andExpect(flash().attributeExists("actionSuccess"));

        assertEquals(Status.IN_PROGRESS, row().getStatus());
    }

    @Test
    void cancellingWithOtherNeedsAnExplanation() throws Exception {
        postCancel("OTHER", " ").andExpect(flash().attribute("actionError", containsString("E-03")));
        assertEquals(Status.OPEN, row().getStatus());

        postCancel("OTHER", "Moved to another room").andExpect(flash().attributeExists("actionSuccess"));

        assertEquals(Status.CANCELLED, row().getStatus());
        mockMvc.perform(get("/tickets/" + id).with(signedIn("requester1", "REQUESTER")))
                .andExpect(content().string(containsString("Moved to another room")))
                .andExpect(content().string(not(containsString("What you can do"))));
    }

    private void resolve(String note) {
        TicketRef ref = ref();
        if (row().getStatus() == Status.OPEN) {
            ref = service.assign(ref, "tech1", null, MANAGER);
        }
        ref = service.changeStatus(ref, Status.IN_PROGRESS, TECH);
        service.resolve(ref, note, TECH);
    }

    private ResultActions postStatus(String target) throws Exception {
        return mockMvc.perform(post("/tickets/" + id + "/status").with(csrf())
                .with(signedIn("requester1", "REQUESTER"))
                .param("version", String.valueOf(row().getVersion())).param("target", target))
                .andExpect(status().is3xxRedirection());
    }

    private ResultActions postCancel(String reason, String explanation) throws Exception {
        return mockMvc.perform(post("/tickets/" + id + "/cancel").with(csrf())
                .with(signedIn("requester1", "REQUESTER"))
                .param("version", String.valueOf(row().getVersion()))
                .param("reason", reason).param("explanation", explanation))
                .andExpect(status().is3xxRedirection());
    }

    private TicketRef ref() {
        return new TicketRef(id, row().getVersion());
    }

    private TicketEntity row() {
        return tickets.findById(id).orElseThrow();
    }
}
