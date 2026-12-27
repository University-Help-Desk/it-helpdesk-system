package edu.university.helpdesk.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import edu.university.helpdesk.TestcontainersConfiguration;

/**
 * BL-51 (#51) / CC-40: the health endpoint includes the database connection. The components are shown only
 * in this test; the application itself shows the status alone (NFR-03).
 */
@SpringBootTest(properties = "management.endpoint.health.show-components=always")
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class HealthDatabaseIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void healthIncludesTheDatabaseConnection() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.components.db.status").value("UP"));
    }
}
