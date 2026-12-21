# Coverage Scope and Reporting

Work item BL-39 (#40), course requirement CC-33.

## What is measured

JaCoCo measures line coverage of the business-logic scope only:

| In scope | Reason |
|---|---|
| `edu.university.helpdesk.domain` | Ticket model, lifecycle and transition rules: the core logic the requirements describe. |
| `edu.university.helpdesk.application` | Use-case services (added with the first service; the package is empty today). |

Excluded on purpose (the exclusion is the `includes` list in `pom.xml`; everything outside the two packages above is left out):

| Excluded | Reason |
|---|---|
| `ItHelpdeskSystemApplication` (main class) | Only starts Spring; covered by the context-load test, no logic. |
| `edu.university.helpdesk.web` | Thin controllers and templates; verified by MockMvc tests (acceptance level), not by a line-coverage target. |
| `edu.university.helpdesk.persistence` | Persistence glue (repositories, mappings); verified by integration tests with a real database when added. |
| `config` and other framework glue | Configuration classes hold no business rules; covered by the configuration tests. |
| `package-info` files | Documentation only, no executable lines. |
| Test code | Not production code. |

A new package that holds business rules must be added to the `includes` in `pom.xml` and to the table above in the
same PR.

## Rule and current figures

`./mvnw verify` runs `jacoco:prepare-agent`, writes the HTML and XML report, and `jacoco:check` fails the build when
line coverage on the scope drops below 80 %.

Measured on `main` plus this change (9 classes in scope):

| Counter | Covered / total | Ratio |
|---|---|---|
| Lines | 91 / 93 | 97.8 % |
| Branches | 16 / 18 | 88.9 % |
| Methods | 28 / 28 | 100 % |

The 80 % target is met, so no shortfall needs justification. The two uncovered lines and two branches are in
`Ticket`.

## Where to find the report

- Locally: `target/site/jacoco/index.html` (HTML) and `target/site/jacoco/jacoco.xml` after `./mvnw verify`.
- CI: every run of the workflow uploads the HTML report as the artifact `coverage-report-<run number>` and prints
  the figures in the job summary (`.github/scripts/coverage_summary.py`).

## No assertion-free tests

- Automated guard: `AssertionPresenceTests` scans `src/test/java` and fails when a `@Test`, `@ParameterizedTest`,
  `@RepeatedTest` or `@TestFactory` method contains none of `assert*`, `verify*`, `fail`, `andExpect`, `expect*`,
  `should*`, `then` or `assumeThat`. It is a source-text check, so a trivial assertion such as `assertThat(true)`
  still passes it.
- Reviewer checklist item (PR template): the assertion must check a meaningful outcome, including invalid input and
  boundaries. Coverage is a floor for finding untested code, not evidence that the behaviour is right.
- Smoke tests need an assertion too (for example `contextLoads` asserts that the application bean exists).
