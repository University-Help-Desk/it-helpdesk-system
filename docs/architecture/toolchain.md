# Toolchain Integration

Work item BL-19 (#19) · course ID CC-24. This page shows how the tools used by the team fit together, what each
one produces as evidence, and where that evidence is linked from the [evidence index](../evidence-index.md).
Diagrams are Mermaid text (DEC-015) and are rendered by GitHub.

## Tools

| Tool | Purpose | Integrates with | Evidence produced |
|---|---|---|---|
| GitHub Issues + Projects | Work items, Kanban board, flow fields | PRs (auto status), milestones | Board history, flow metrics |
| Git + GitHub PRs | Version control, review | Issues (`Closes #n`), Actions | Branches, commits, reviews |
| GitHub Actions | CI/CD pipeline as code | PRs, GHCR, releases | Run history, test reports, coverage |
| GHCR | Container image registry | Actions, Docker Compose | Versioned images |
| Docker / Compose | Packaging and test environment | GHCR, PostgreSQL | Reproducible deployment |
| Testcontainers + PostgreSQL 17 + Flyway | Integration tests against a real database; schema migrations (`V1__initial_schema.sql`) | Maven `verify`, Docker, GitHub Actions | Test reports (`TicketRepositoryIntegrationTests`), migration log |
| Markdown in `docs/` | Versioned documentation | Repository | SRS, decisions, evidence index |

## Status of each integration

| Integration | Status | Where it lives |
|---|---|---|
| Issue, board fields and board automation (PR linked to issue moves the card to Review; merge moves it to Done) | In use | [kanban-policy.md](../process/kanban-policy.md) |
| Branch, commit format, PR template, review by a different member | In use | [CONTRIBUTING.md](../../CONTRIBUTING.md), [pull_request_template.md](../../.github/pull_request_template.md) |
| CI job "Build and test" on every push and pull request: JDK 21, `./mvnw -B -ntp verify`, test summary in the job summary (`.github/scripts/test_summary.py`), Surefire reports uploaded as the artifact `test-reports-<run number>` (30 days). Spring tests start a PostgreSQL 17 container through Testcontainers on the runner's Docker | In use | [ci.yml](../../.github/workflows/ci.yml) |
| Docker (local PostgreSQL with `docker run`; Testcontainers containers in tests and CI) | In use | [setup-guide.md](../operations/setup-guide.md), [CONTRIBUTING.md](../../CONTRIBUTING.md) |
| Coverage report: JaCoCo runs in `./mvnw verify` with an 80 % line rule on `domain` and `application`; CI prints the figures in the job summary (`.github/scripts/coverage_summary.py`) and uploads the HTML report as the artifact `coverage-report-<run number>` (30 days) | In use | [coverage.md](../testing/coverage.md), [ci.yml](../../.github/workflows/ci.yml) |
| Container image build and push to GHCR, on a `v*` tag | In use since v1.0.0-rc.1 | [release.yml](../../.github/workflows/release.yml), [first run](https://github.com/University-Help-Desk/it-helpdesk-system/actions/runs/52795044530) |
| Docker Compose (application and PostgreSQL) and the container image: `Dockerfile` (multi-stage, non-root), `compose.yaml` (PostgreSQL 17 and the application with health checks); CI job "Docker image build" builds the image after "Build and test" | In use | [setup-guide.md](../operations/setup-guide.md) |
| Test deployment with health check and smoke test (release workflow) | In use since v1.0.0-rc.1 | [deployment.md](../operations/deployment.md), [first run](https://github.com/University-Help-Desk/it-helpdesk-system/actions/runs/52795044530) |
| Rollback and recovery: procedure, rehearsed locally on 30 Dec 2026 | In use | [rollback.md](../operations/rollback.md) |

## Flow from issue to deployment

Solid boxes and arrows exist today. Dashed boxes and arrows are planned and are not implemented yet.

```mermaid
flowchart LR
    ISS["GitHub Issue<br/>(work item, acceptance criteria)"]
    BR["Git branch<br/>(issue number in name)"]
    PR["Pull request<br/>(Closes #n, template)"]
    CI["GitHub Actions: Build and test<br/>(mvnw verify)"]
    REP["Test reports<br/>(job summary and artifact)"]
    REV["Review by another member"]
    MRG["Merge to main"]
    DONE["Board: Done<br/>(issue closed, Completed entered by hand)"]
    DOCS["docs/ in the same PR<br/>(SRS, ADRs, diagrams, logs)"]
    IMG["Build image and push to GHCR"]
    CMP["Docker Compose<br/>(app + PostgreSQL)"]
    DEP["Test deployment<br/>(health check, smoke test)"]

    ISS -->|"create branch, card to In Progress"| BR
    BR -->|"push, open PR, card to Review"| PR
    DOCS --- PR
    PR -->|"triggers"| CI
    CI --> REP
    CI -->|"green"| REV
    REP -->|"linked as evidence"| REV
    REV -->|"approved"| MRG
    MRG -->|"auto"| DONE
    MRG -->|"release tag"| IMG
    IMG -.-> CMP
    CMP -.-> DEP

    classDef planned stroke-dasharray: 5 5,fill:#f6f6f6,color:#555;
    class IMG,DEP planned;
```

CI also runs on every push to any branch (not only on PRs), so a failing run is kept as evidence even when a fix
is pushed right after.

## Evidence per tool

| Tool | Evidence it produces | Linked from the evidence index as |
|---|---|---|
| GitHub Issues + Projects | Issues with acceptance criteria, board history, Started/Completed fields | "Method and Kanban policies", "Flow metrics and bottleneck analysis" ([process/flow-metrics/](../process/flow-metrics/)), "Individual contributions" |
| Git + GitHub PRs | Branches, commits (message format `ID (#n): ...`), PR descriptions, review records, TDD tags | "TDD cycles", "Traceability" (requirement, issue, PR, tests) |
| GitHub Actions | Run history per commit, job summary, Surefire report artifacts; failed runs diagnosed in [operations/ci-failures.md](../operations/ci-failures.md) | "Test reports and coverage" (CI run links), "CI history and failure diagnosis" |
| GHCR | Versioned images tagged with the release | "Deployment, independent setup, rollback" |
| Testcontainers + Flyway | Test runs against PostgreSQL 17, applied migration in the application log | "Test reports and coverage", "Traceability" (via the tests) |
| Docker Compose | Reproducible local and test environment (`compose.yaml`), setup log | "Deployment, independent setup, rollback" ([operations/](../operations/)) |
| Markdown in `docs/` | SRS, ADRs, decision log, UML, AI-assistance log, this page | "UML and architecture decisions", "SRS and requirements" and the other documentation rows |
