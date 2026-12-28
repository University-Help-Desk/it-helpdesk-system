# Definition of Done

Status: **v1.0** – agreed by all four members: three on 2026-12-09, Turhan Gündüzoğlu on 2026-12-23 (#62).
The last agreement was recorded late: the walking skeleton was merged on 2026-12-10 and the first business feature on
2026-12-19, before all four had agreed in writing.
Later changes are recorded in the history table.

## Work item Done (every item)

- [ ] Acceptance criteria are met and the behavior is linked to a requirement or work-item ID.
- [ ] Relevant automated tests pass; tests contain meaningful assertions
      (core rules: developed test-first).
- [ ] A different team member reviewed and approved the PR.
- [ ] Required CI checks pass.
- [ ] Required documentation, diagrams and the traceability matrix are updated.
- [ ] No unresolved critical defect prevents the intended use.
- [ ] The change is merged to `main`, the issue is closed and the item is traceable.

For documentation-only items, "tests" means links and IDs are checked and another member reviewed the text.

## Release ready (in addition)

Code complete is not the same as release ready. A release additionally requires:

- [ ] Version tag `vX.Y.Z` on the exact source revision.
- [ ] Release notes listing completed issues, PRs and the CI run.
- [ ] Container image built by the pipeline from that revision.
- [ ] Deployed to the test environment; health check and smoke test pass.
- [ ] Known limitations and open defects documented.

## Rules

- Unfinished work is never moved to Done because a checkpoint date has arrived; record it and its risk.
- When an item is split, the original goal is preserved and the undelivered part is stated.

## History

| Version | Date | Change | Agreed by |
|---|---|---|---|
| 1.0 | 2026-12-09 | Initial definition | Cem Ayyıldız (author), Ahmet Murat Akarsu (PR #67 comment, 2026-12-09), Rıdvan Şevki Karslı (PR #67 review, 2026-12-09); Turhan Gündüzoğlu (comment on #62, 2026-12-23) |
