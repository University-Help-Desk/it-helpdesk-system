# Contributing

This guide is the team's working agreement for code and documentation changes.
Process details live in [docs/process/kanban-policy.md](docs/process/kanban-policy.md) and
[docs/process/definition-of-done.md](docs/process/definition-of-done.md).

## 1. Workflow

1. Pick an item from **Ready** on the [board](https://github.com/orgs/University-Help-Desk/projects/1)
   only if *In Progress* has fewer than 3 items. Assign yourself and set the **Started** date.
2. Create a short-lived branch from an up-to-date `main` (target: merged within 3 working days).
3. For business rules, work test-first (see §4). Commit small, meaningful steps.
4. Open a pull request, fill in the template, link the issue (`Closes #<n>`), request a reviewer
   who is not the author. Move the card to **Review** (Review WIP limit: 2).
5. Address review comments. Merge only when CI is green and at least one other member approved.
6. Set the **Completed** date when the item reaches **Done**.

## 2. Branch names

```
<type>/<issue#>-<REQ-ID>-<short-slug>
```
Types: `feat`, `fix`, `test`, `docs`, `chore`, `ci`, `refactor`.
Examples: `feat/27-SR-05-invalid-transition`, `docs/9-FS-01-transition-spec`, `chore/55-repository-standards`.
Omit `<REQ-ID>` only when the item has no requirement ID.

## 3. Commit messages

```
<REQ-ID or BL-ID> (#<issue>): <imperative summary, ≤ 72 chars>

<optional body: why, not what>
```
Example: `SR-05 (#27): reject invalid ticket transition`

## 4. TDD commits and evidence

Core business rules (permissions, lifecycle, deadlines, escalation, reopening) are developed
Red → Green → Refactor. For a documented TDD cycle:

```
TDD-03 RED SR-05 (#27): add failing test for invalid transition
TDD-03 GREEN SR-05 (#27): reject transitions not allowed by FS-01
TDD-03 REFACTOR SR-05 (#27): extract transition table
```
- Run the tests at the RED commit and save the **real** failure output (local log or CI run link).
  Never reconstruct output afterwards.
- Push evidence tags so revisions survive branch deletion:
  `git tag tdd/TDD-03-red <sha>` (also `-green`, `-refactor`) and `git push origin --tags`.
- Record the cycle in [docs/testing/tdd-evidence/](docs/testing/tdd-evidence/).
- A failing RED commit may live on a feature branch; `main` must always pass.
- Every `@SpringBootTest` class needs `@Import(TestcontainersConfiguration.class)`; without it the
  context fails at startup with no datasource. Docker must be running for `./mvnw verify`.

## 5. Pull requests

- One work item per PR where practical; keep PRs small.
- Title: `#<issue> <REQ-ID>: <summary>`.
- Fill every section of the PR template (behavior change, requirements, tests, limitations).
- **Full verify before the review (PI-02).** Before opening a pull request that changes code, tests, page
  templates, scripts or the build, the author must obtain a successful full `./mvnw verify` for the latest
  commit, either locally with Docker or through the CI run of the branch push (CI runs on every push, also
  without a pull request). Write the result or the link to the run in the PR. The same applies before you
  request another review. Unit tests alone missed errors that CI found later (PR #107 and PR #135, see
  [CI failure diagnosis](docs/operations/ci-failures.md) and
  [process improvements](docs/process/process-improvements.md)). Intentional failing commits used during TDD
  (RED) are allowed on development branches.
- Merge strategy: **merge commit only** (squash and rebase are disabled so TDD history stays in `main`).
  Head branches are deleted automatically after merge.

## 6. Code review

- Reviewer ≠ author. For paired work a third member reviews when possible.
- Comment on behavior, requirement alignment, tests and maintainability. An approval without
  any comment needs at least a one-line statement of what was checked.
- Request the reviewer given by the review rotation for the current period
  ([Kanban policy section 9.1](docs/process/kanban-policy.md#91-review-rotation)).
- Emergency exception (e.g. `main` broken): merge may happen with a recorded reason in the PR;
  a retro-review must follow within 24 hours.

> Branch protection was not available while the repository was private on the GitHub Free plan. The repository
> is public since 31 December 2026 (DEC-016), and branch protection is not switched on. These review and CI rules are therefore an explicit team policy (decision DEC-003) rather than
> a technical setting. Every member is responsible for following them.

## 7. Data, secrets and configuration

- Synthetic data only. No real names, e-mails or support records.
- Never commit credentials, tokens or `.env` files. Use `.env.example` with placeholders.

## 8. Language

All code, documentation, issues, commits and PRs are written in **English**.
