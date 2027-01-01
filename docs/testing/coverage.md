# Coverage Scope and Reporting

Work item BL-39 (#40), course requirements CC-33 and NFR-05 of the SRS (at least 80 % line coverage of core logic,
checked with JaCoCo).

## What is measured

JaCoCo measures line coverage of the business-logic scope only:

| In scope | Reason |
|---|---|
| `edu.university.helpdesk.domain` | Ticket model, lifecycle and transition rules: the core logic the requirements describe. |
| `edu.university.helpdesk.application` | Use-case services: create and change tickets, queues, dashboard, scheduled automation. |

Excluded on purpose (the exclusion is the `includes` list in `pom.xml`; everything outside the two packages above is left out):

| Excluded | Reason |
|---|---|
| `ItHelpdeskSystemApplication` (main class) | Only starts Spring; covered by the context-load test, no logic. |
| `edu.university.helpdesk.web` | Thin controllers and templates; verified by MockMvc tests (acceptance level), not by a line-coverage target. |
| `edu.university.helpdesk.persistence` | JPA entities and Spring Data repositories: mostly field mapping and generated query methods, no business rules. Verified by Testcontainers integration tests against PostgreSQL (`TicketRepositoryIntegrationTests`), which check the schema and mapping rather than logic. See the note below the figures. |
| `config` and other framework glue | Configuration classes hold no business rules; covered by the configuration tests. |
| `package-info` files | Documentation only, no executable lines. |
| Test code | Not production code. |

A new package that holds business rules must be added to the `includes` in `pom.xml` and to the table above in the
same PR.

## Rule and current figures

`./mvnw verify` runs `jacoco:prepare-agent`, writes the HTML and XML report, and `jacoco:check` fails the build when
line coverage on the scope drops below 80 %.

**Final figure (30 Dec 2026, `main` at `16e40f4`):** 752 of 756 lines, 99.5 % ([NFR-05](nfr-checks.md)).

First measurement, when the rule was added on 22 Dec 2026 (#98; 9 classes in scope):

| Counter | Covered / total | Ratio |
|---|---|---|
| Lines | 91 / 93 | 97.8 % |
| Branches | 16 / 18 | 88.9 % |
| Methods | 28 / 28 | 100 % |

The 80 % target is met, so no shortfall needs justification. The two uncovered lines and two branches are in
`Ticket`. The figures did not change when `persistence` and the Testcontainers tests arrived, because that code is
outside the scope.

Why `persistence` stays out: the rule is "business logic = domain + application". Including the entities and
repositories would measure mapping boilerplate and let it dilute or inflate the figure of the code that matters.
For information only, with `persistence` added to the `includes` the bundle would read 131 / 138 lines (94.9 %;
`persistence` alone 40 / 45 lines, 88.9 %), so the exclusion is a scope decision and does not hide a shortfall.
Reconsider when persistence code gains logic (custom queries, mapping rules).

## Where to find the report

- Locally: `target/site/jacoco/index.html` (HTML) and `target/site/jacoco/jacoco.xml` after `./mvnw verify`.
- CI: every run of the workflow uploads the HTML report as the artifact `coverage-report-<run number>` and prints
  the figures in the job summary (`.github/scripts/coverage_summary.py`).
- After a failed build the workflow writes the report with `jacoco:report`, so it is uploaded and summarized also
  when tests fail. It then covers only the tests that ran; the test summary names a test group that did not run.

## No assertion-free tests

- Automated guard: `AssertionPresenceTests` scans `src/test/java` and fails when a `@Test`, `@ParameterizedTest`,
  `@RepeatedTest` or `@TestFactory` method contains none of `assert*`, `verify*`, `fail`, `andExpect`, `expect*`,
  `should*`, `then` or `assumeThat`. It is a source-text check, so a trivial assertion such as `assertThat(true)`
  still passes it. Annotation arguments with braces (`@ValueSource(strings = {"", " "})`, `@CsvSource({...})`) are
  skipped correctly; detector tests in `AssertionPresenceTests` cover this case, an `@EnumSource` test and a test
  with further annotations.
- Reviewer checklist item (PR template): the assertion must check a meaningful outcome, including invalid input and
  boundaries. Coverage is a floor for finding untested code, not evidence that the behaviour is right.
- Smoke tests need an assertion too (for example `contextLoads` asserts that the application bean exists).
