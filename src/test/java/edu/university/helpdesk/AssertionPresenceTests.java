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

	/** The annotation that marks a test method. Its arguments (which may contain braces) are skipped by hand. */
	private static final Pattern TEST_ANNOTATION = Pattern
			.compile("@(?:Test|ParameterizedTest|RepeatedTest|TestFactory)\\b");

	/** The method signature that follows the annotations, up to and including the opening brace of the body. */
	private static final Pattern SIGNATURE = Pattern
			.compile("[^{};@(]*?(\\w+)\\s*\\([^)]*\\)\\s*(?:throws[^{]*)?\\{");

	private static final Pattern ASSERTION = Pattern.compile(
			"\\b(?:assert\\w*|verify\\w*|fail|andExpect|expect\\w*|should\\w*|then|assumeThat)\\s*\\(|\\.andExpect\\b");

	/** Number of test methods found by the last call of {@link #assertionFreeMethods}. */
	private int inspected;

	@Test
	void everyTestMethodContainsAnAssertion() throws IOException {
		List<String> assertionFree = new ArrayList<>();
		List<Path> files;
		try (Stream<Path> walk = Files.walk(TEST_SOURCES)) {
			files = walk.filter(p -> p.toString().endsWith(".java")).toList();
		}
		int total = 0;
		for (Path file : files) {
			for (String name : assertionFreeMethods(Files.readString(file))) {
				assertionFree.add(file.getFileName() + "#" + name);
			}
			total += inspected;
		}
		assertThat(total).as("test methods inspected").isGreaterThan(0);
		assertThat(assertionFree).as("test methods without any assertion").isEmpty();
	}

	@Test
	void theDetectorFlagsAMethodWithoutAssertion() {
		assertThat(assertionFreeMethods("@Test void empty() { int x = 1; }")).containsExactly("empty");
		assertThat(inspected).isEqualTo(1);
	}

	@Test
	void theDetectorFlagsParameterizedTestsWhoseAnnotationContainsBraces() {
		String code = """
				@ParameterizedTest
				@ValueSource(strings = {"", " "})
				void blankValueSource(String value) { int x = 1; }

				@ParameterizedTest
				@CsvSource({"a,b", "c,d"})
				void blankCsvSource(String a, String b) { int x = 1; }

				@ParameterizedTest
				@EnumSource(Status.class)
				void blankEnumSource(Status status) { int x = 1; }
				""";
		assertThat(assertionFreeMethods(code)).containsExactly("blankValueSource", "blankCsvSource",
				"blankEnumSource");
		assertThat(inspected).isEqualTo(3);
	}

	@Test
	void theDetectorAcceptsParameterizedTestsWithAnAssertion() {
		String code = """
				@ParameterizedTest
				@ValueSource(strings = {"", " "})
				void withAssertion(String value) { assertThat(value).isBlank(); }

				@Test
				@DisplayName("a title (with parentheses) and { a brace")
				void titled() throws Exception { assertThat(1).isEqualTo(1); }
				""";
		assertThat(assertionFreeMethods(code)).isEmpty();
		assertThat(inspected).isEqualTo(2);
	}

	/** Returns the names of the test methods in {@code source} that contain no assertion. */
	private List<String> assertionFreeMethods(String source) {
		String code = stripCommentsAndLiterals(source);
		List<String> result = new ArrayList<>();
		inspected = 0;
		Matcher annotation = TEST_ANNOTATION.matcher(code);
		int from = 0;
		while (annotation.find(from)) {
			int pos = skipAnnotations(code, annotation.start());
			Matcher signature = SIGNATURE.matcher(code).region(pos, code.length());
			if (!signature.lookingAt()) {
				from = annotation.end();
				continue;
			}
			inspected++;
			int open = signature.end() - 1;
			String body = bodyFrom(code, open);
			if (!ASSERTION.matcher(body).find()) {
				result.add(signature.group(1));
			}
			from = open + 1;
		}
		return result;
	}

	/** Skips consecutive annotations, including their (possibly nested) argument lists, starting at an '@'. */
	private static int skipAnnotations(String code, int start) {
		int i = start;
		while (i < code.length()) {
			while (i < code.length() && Character.isWhitespace(code.charAt(i))) {
				i++;
			}
			if (i >= code.length() || code.charAt(i) != '@') {
				break;
			}
			i++;
			while (i < code.length() && (Character.isJavaIdentifierPart(code.charAt(i)) || code.charAt(i) == '.')) {
				i++;
			}
			int j = i;
			while (j < code.length() && Character.isWhitespace(code.charAt(j))) {
				j++;
			}
			if (j < code.length() && code.charAt(j) == '(') {
				i = closingParenthesis(code, j) + 1;
			}
		}
		return i;
	}

	/** Returns the index of the parenthesis that closes the one at {@code open}. */
	private static int closingParenthesis(String code, int open) {
		int depth = 0;
		for (int i = open; i < code.length(); i++) {
			char c = code.charAt(i);
			if (c == '(') {
				depth++;
			}
			else if (c == ')' && --depth == 0) {
				return i;
			}
		}
		return code.length() - 1;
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
			else if (src.startsWith("\"\"\"", i)) {
				int end = src.indexOf("\"\"\"", i + 3);
				i = end < 0 ? src.length() : end + 3;
				out.append("\"\"");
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
