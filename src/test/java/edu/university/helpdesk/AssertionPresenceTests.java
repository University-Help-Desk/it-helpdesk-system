package edu.university.helpdesk;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/**
 * Guard for "no assertion-free tests" (BL-39, CC-33): every test method under src/test/java must contain at least
 * one assertion, verification or explicit failure. This is a static check of the source text, so it cannot prove an
 * assertion is meaningful; that remains a review item (docs/testing/coverage.md).
 */
class AssertionPresenceTests {

	private static final Path TEST_SOURCES = Path.of("src", "test", "java");

	private static final Pattern TEST_METHOD = Pattern
			.compile("@(?:Test|ParameterizedTest|RepeatedTest|TestFactory)\\b[^{;]*?\\)\\s*(?:throws[^{]*)?\\{");

	private static final Pattern METHOD_NAME = Pattern.compile("(\\w+)\\s*\\([^)]*\\)\\s*(?:throws[^{]*)?\\{$");

	private static final Pattern ASSERTION = Pattern.compile(
			"\\b(?:assert\\w*|verify\\w*|fail|andExpect|expect\\w*|should\\w*|then|assumeThat)\\s*\\(|\\.andExpect\\b");

	@Test
	void everyTestMethodContainsAnAssertion() throws IOException {
		List<String> assertionFree = new ArrayList<>();
		List<Path> files;
		try (Stream<Path> walk = Files.walk(TEST_SOURCES)) {
			files = walk.filter(p -> p.toString().endsWith(".java")).toList();
		}
		int inspected = 0;
		for (Path file : files) {
			String code = stripCommentsAndLiterals(Files.readString(file));
			Matcher m = TEST_METHOD.matcher(code);
			while (m.find()) {
				inspected++;
				String body = bodyFrom(code, m.end() - 1);
				if (!ASSERTION.matcher(body).find()) {
					Matcher name = METHOD_NAME.matcher(m.group());
					assertionFree.add(file.getFileName() + "#" + (name.find() ? name.group(1) : m.group()));
				}
			}
		}
		assertThat(inspected).as("test methods inspected").isGreaterThan(0);
		assertThat(assertionFree).as("test methods without any assertion").isEmpty();
	}

	@Test
	void theDetectorFlagsAMethodWithoutAssertion() {
		String code = stripCommentsAndLiterals("@Test void empty() { int x = 1; }");
		Matcher m = TEST_METHOD.matcher(code);
		assertThat(m.find()).isTrue();
		assertThat(ASSERTION.matcher(bodyFrom(code, m.end() - 1)).find()).isFalse();
	}

	/** Returns the text of the block whose opening brace is at {@code open}. */
	private static String bodyFrom(String code, int open) {
		int depth = 0;
		for (int i = open; i < code.length(); i++) {
			char c = code.charAt(i);
			if (c == '{') {
				depth++;
			}
			else if (c == '}' && --depth == 0) {
				return code.substring(open, i + 1);
			}
		}
		return code.substring(open);
	}

	/** Blanks comments, string/char literals so that braces and words inside them are ignored. */
	private static String stripCommentsAndLiterals(String src) {
		StringBuilder out = new StringBuilder(src.length());
		int i = 0;
		while (i < src.length()) {
			char c = src.charAt(i);
			if (src.startsWith("//", i)) {
				while (i < src.length() && src.charAt(i) != '\n') {
					i++;
				}
			}
			else if (src.startsWith("/*", i)) {
				int end = src.indexOf("*/", i + 2);
				i = end < 0 ? src.length() : end + 2;
			}
			else if (c == '"' || c == '\'') {
				i++;
				while (i < src.length() && src.charAt(i) != c) {
					i += src.charAt(i) == '\\' ? 2 : 1;
				}
				i++;
				out.append(c).append(c);
			}
			else {
				out.append(c);
				i++;
			}
		}
		return out.toString();
	}

}
