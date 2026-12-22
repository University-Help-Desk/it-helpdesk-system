package edu.university.helpdesk.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;
import org.springframework.core.env.Environment;

import edu.university.helpdesk.TestcontainersConfiguration;

/**
 * BL-44 (#49): the HTTP port is taken from SERVER_PORT, with 8080 as the local default.
 */
class ServerPortConfigurationTests {

	@Nested
	@SpringBootTest(webEnvironment = WebEnvironment.NONE, properties = "SERVER_PORT=9191")
	@Import(TestcontainersConfiguration.class)
	class WhenServerPortIsSet {

		@Autowired
		private Environment environment;

		@Test
		void serverPortComesFromTheEnvironmentVariable() {
			assertThat(environment.getProperty("server.port")).isEqualTo("9191");
		}

	}

	@Nested
	@SpringBootTest(webEnvironment = WebEnvironment.NONE)
	@Import(TestcontainersConfiguration.class)
	class WhenServerPortIsNotSet {

		@Autowired
		private Environment environment;

		@Test
		void serverPortDefaultsTo8080() {
			assertThat(environment.getProperty("server.port")).isEqualTo("8080");
		}

	}

}
