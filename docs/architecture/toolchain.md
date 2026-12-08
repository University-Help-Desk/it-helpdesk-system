# Toolchain Integration

| Tool | Purpose | Integrates with | Evidence produced |
|---|---|---|---|
| GitHub Issues + Projects | Work items, Kanban board, flow fields | PRs (auto status), milestones | Board history, flow metrics |
| Git + GitHub PRs | Version control, review | Issues (`Closes #n`), Actions | Branches, commits, reviews |
| GitHub Actions | CI/CD pipeline as code | PRs, GHCR, releases | Run history, test reports, coverage |
| GHCR | Container image registry | Actions, Docker Compose | Versioned images |
| Docker / Compose | Packaging and test environment | GHCR, PostgreSQL | Reproducible deployment |
| Markdown in `docs/` | Versioned documentation | Repository | SRS, decisions, evidence index |
