package edu.university.helpdesk.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/**
 * BL-44 (#49): environment-specific values are externalized and documented,
 * and no credential is written directly into the application configuration.
 */
class ConfigurationHygieneTests {

	private static final Path RESOURCES = Path.of("src/main/resources");

	private static final Path ENV_EXAMPLE = Path.of(".env.example");

	private static final Pattern PLACEHOLDER = Pattern.compile("\\$\\{([A-Z][A-Z0-9_]*)(?::[^}]*)?}");

	private static final Pattern SENSITIVE_KEY = Pattern.compile("(?i).*(password|secret|token|credential|api-?key).*");

	@Test
	void everyEnvironmentVariableUsedInConfigurationIsListedInEnvExample() throws IOException {
		Set<String> used = new java.util.TreeSet<>();
		for (String line : configurationLines()) {
			Matcher matcher = PLACEHOLDER.matcher(line);
			while (matcher.find()) {
				used.add(matcher.group(1));
			}
		}

		assertThat(used).as("configuration should read at least one environment variable").isNotEmpty();
		assertThat(envExampleNames()).containsAll(used);
	}

	@Test
	void sensitivePropertiesAreNeverHardCoded() throws IOException {
		List<String> hardCoded = configurationLines().stream()
			.filter(line -> !line.isBlank() && !line.startsWith("#"))
			.filter(line -> line.contains("="))
			.filter(line -> SENSITIVE_KEY.matcher(line.substring(0, line.indexOf('='))).matches())
			.filter(line -> !line.substring(line.indexOf('=') + 1).trim().matches("\\$\\{[A-Z][A-Z0-9_]*}"))
			.toList();

		assertThat(hardCoded).as("sensitive properties must be a ${ENV_VAR} placeholder without a default").isEmpty();
	}

	private static List<String> configurationLines() throws IOException {
		try (Stream<Path> files = Files.list(RESOURCES)) {
			List<Path> propertyFiles = files
				.filter(path -> path.getFileName().toString().matches("application.*\\.properties"))
				.toList();
			assertThat(propertyFiles).as("application properties files").isNotEmpty();
			List<String> lines = new java.util.ArrayList<>();
			for (Path file : propertyFiles) {
				Files.readAllLines(file).stream().map(String::trim).forEach(lines::add);
			}
			return lines;
		}
	}

	private static Set<String> envExampleNames() throws IOException {
		return Files.readAllLines(ENV_EXAMPLE).stream()
			.map(String::trim)
			.filter(line -> !line.isEmpty() && !line.startsWith("#") && line.contains("="))
			.map(line -> line.substring(0, line.indexOf('=')).trim())
			.collect(Collectors.toSet());
	}

}
