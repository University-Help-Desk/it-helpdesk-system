package edu.university.helpdesk.persistence;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import edu.university.helpdesk.TestcontainersConfiguration;

/**
 * Regression test for DEF-03 in the defect log (#63): PostgreSQL refuses a second user row with the same
 * login name (Flyway V2), so two first submissions cannot create the same user twice. Synthetic data only.
 */
@SpringBootTest(webEnvironment = WebEnvironment.NONE)
@Import(TestcontainersConfiguration.class)
@Transactional
class UserNameUniqueIntegrationTests {

    private static final String INSERT_USER = "INSERT INTO users (id, name, role) VALUES (?, ?, 'REQUESTER')";

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void secondUserRowWithTheSameNameIsRejected() {
        jdbc.update(INSERT_USER, UUID.randomUUID(), "Defect Log Requester");

        assertThatThrownBy(() -> jdbc.update(INSERT_USER, UUID.randomUUID(), "Defect Log Requester"))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("users_name_unique");
    }
}
