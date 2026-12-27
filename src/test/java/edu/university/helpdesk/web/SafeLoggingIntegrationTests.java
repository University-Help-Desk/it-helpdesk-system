package edu.university.helpdesk.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import edu.university.helpdesk.TestcontainersConfiguration;

/**
 * BL-51 (#51) / CC-40: the log shows the request ID and the ticket ID, and it does not show the password,
 * the user name or the text that the user typed. Synthetic data only.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
@ExtendWith(OutputCaptureExtension.class)
class SafeLoggingIntegrationTests {

    private static final String DEMO_PASSWORD = "helpdesk-demo-only";
    private static final String UUID_PATTERN = "[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void loginAndTicketCreationLogIdsButNoPasswordUserNameOrTypedText(CapturedOutput output) throws Exception {
        mockMvc.perform(post("/login")
                        .with(csrf())
                        .header(RequestIdFilter.HEADER, "login-req-0001")
                        .param("username", "requester1")
                        .param("password", DEMO_PASSWORD))
                .andExpect(authenticated().withUsername("requester1"));

        MvcResult created = mockMvc.perform(post("/tickets")
                        .with(user("requester1").roles("REQUESTER"))
                        .with(csrf())
                        .header(RequestIdFilter.HEADER, "create-req-0002")
                        .param("title", "Zebra-Printer-7731 does not print")
                        .param("description", "Quokka-detail-9942 appears on the display")
                        .param("category", "HARDWARE")
                        .param("requestType", "INCIDENT")
                        .param("location", "Wombat-Hall-5518"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string(RequestIdFilter.HEADER, "create-req-0002"))
                .andReturn();
        String ticketId = created.getResponse().getRedirectedUrl().replaceFirst(".*created=", "");

        assertThat(output.getOut())
                .contains("[login-req-0001] ")
                .contains("request method=POST path=/login status=302")
                .contains("[create-req-0002] ")
                .contains("ticket created ticketId=" + ticketId + " category=HARDWARE requestType=INCIDENT")
                .contains("request method=POST path=/tickets status=302")
                .doesNotContain(DEMO_PASSWORD)
                .doesNotContain("requester1")
                .doesNotContain("Zebra-Printer-7731")
                .doesNotContain("Quokka-detail-9942")
                .doesNotContain("Wombat-Hall-5518")
                .doesNotContain("_csrf");
    }

    @Test
    void rejectedSubmissionLogsTheFieldNameButNotTheTypedText(CapturedOutput output) throws Exception {
        mockMvc.perform(post("/tickets")
                        .with(user("requester1").roles("REQUESTER"))
                        .with(csrf())
                        .header(RequestIdFilter.HEADER, "reject-req-0003")
                        .param("title", "Zebra-Printer-7731 does not print")
                        .param("description", "Quokka-detail-9942 appears on the display")
                        .param("category", "Okapi-Category-6604")
                        .param("requestType", "INCIDENT")
                        .param("location", "Wombat-Hall-5518"))
                .andExpect(status().isBadRequest());

        assertThat(output.getOut())
                .contains("[reject-req-0003] ")
                .contains("ticket submission rejected field=category")
                .contains("request method=POST path=/tickets status=400")
                .doesNotContain("Okapi-Category-6604")
                .doesNotContain("Zebra-Printer-7731")
                .doesNotContain("Quokka-detail-9942");
    }

    @Test
    void queryStringIsNotLogged(CapturedOutput output) throws Exception {
        mockMvc.perform(get("/login").param("token", "Narwhal-Token-3390"))
                .andExpect(status().isOk());

        assertThat(output.getOut())
                .contains("request method=GET path=/login status=200")
                .doesNotContain("Narwhal-Token-3390");
    }

    @Test
    void requestWithoutAnIdGetsAGeneratedOne() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(header().string(RequestIdFilter.HEADER, matchesPattern(UUID_PATTERN)));
    }

    @Test
    void unsafeRequestIdFromTheClientIsReplaced(CapturedOutput output) throws Exception {
        mockMvc.perform(get("/login").header(RequestIdFilter.HEADER, "bad id] ERROR forged line"))
                .andExpect(header().string(RequestIdFilter.HEADER, matchesPattern(UUID_PATTERN)));

        assertThat(output.getOut()).doesNotContain("forged line");
    }

    @Test
    void healthChecksAreNotLoggedAsRequests(CapturedOutput output) throws Exception {
        mockMvc.perform(get("/actuator/health").header(RequestIdFilter.HEADER, "health-req-0004"))
                .andExpect(status().isOk())
                .andExpect(header().string(RequestIdFilter.HEADER, "health-req-0004"));

        assertThat(output.getOut()).doesNotContain("health-req-0004");
    }
}
