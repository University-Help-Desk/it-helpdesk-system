package edu.university.helpdesk.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import edu.university.helpdesk.TestcontainersConfiguration;

/**
 * BL-25b (#108), SR-01 / SR-16 / NFR-03: the login accounts are rows of {@code users}, and a ticket
 * belongs to the {@code users.id} of the signed-in person. Synthetic accounts only.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class DatabaseLoginIntegrationTests {

    private static final String PASSWORD = "helpdesk-demo-only";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void seededAccountsCoverEveryRoleAndStoreOnlyBcryptHashes() {
        List<Map<String, Object>> accounts = jdbc.queryForList(
                "SELECT name, role, password_hash FROM users WHERE password_hash IS NOT NULL ORDER BY name");

        assertThat(accounts).extracting(row -> row.get("name") + " " + row.get("role")).containsExactly(
                "manager1 MANAGER", "requester1 REQUESTER", "requester2 REQUESTER",
                "tech1 TECHNICIAN", "tech2 TECHNICIAN");
        assertThat(accounts).allSatisfy(row -> assertThat((String) row.get("password_hash")).startsWith("$2"));
    }

    @Test
    void ticketOfASignedInUserCarriesTheirUsersId() throws Exception {
        MockHttpSession session = signIn("requester1");

        String location = mockMvc.perform(post("/tickets").session(session).with(csrf())
                        .param("title", "Printer offline")
                        .param("description", "The lab printer does not print.")
                        .param("category", "HARDWARE")
                        .param("requestType", "INCIDENT")
                        .param("location", "Lab 101"))
                .andReturn().getResponse().getRedirectedUrl();
        UUID ticket = UUID.fromString(location.substring(location.indexOf('=') + 1));

        assertThat(jdbc.queryForObject("SELECT requester_id FROM tickets WHERE id = ?", UUID.class, ticket))
                .isEqualTo(jdbc.queryForObject("SELECT id FROM users WHERE name = 'requester1'", UUID.class));
    }

    @Test
    void ownershipFollowsTheIdWhenTheUserNameChanges() throws Exception {
        MockHttpSession session = signIn("requester1");
        String location = mockMvc.perform(post("/tickets").session(session).with(csrf())
                        .param("title", "Renamed account")
                        .param("description", "Ownership must not depend on the name.")
                        .param("category", "SOFTWARE")
                        .param("requestType", "INCIDENT")
                        .param("location", "Lab 101"))
                .andReturn().getResponse().getRedirectedUrl();
        jdbc.update("UPDATE users SET name = 'requester1-renamed' WHERE name = 'requester1'");

        String page = mockMvc.perform(get("/tickets").session(signIn("requester1-renamed")))
                .andReturn().getResponse().getContentAsString();

        assertThat(location).isNotNull();
        assertThat(page).contains("Renamed account");
    }

    @Test
    void userRowWithoutPasswordHashCannotSignIn() throws Exception {
        jdbc.update("INSERT INTO users (id, name, role) VALUES (gen_random_uuid(), 'no-password', 'REQUESTER')");

        mockMvc.perform(formLogin().user("no-password").password(PASSWORD)).andExpect(unauthenticated());
    }

    private MockHttpSession signIn(String name) throws Exception {
        return (MockHttpSession) mockMvc.perform(formLogin().user(name).password(PASSWORD))
                .andExpect(authenticated())
                .andReturn().getRequest().getSession(false);
    }
}
