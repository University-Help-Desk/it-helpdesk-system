# Process Improvements

Each improvement must be based on observed data and show before-and-after evidence. All times are Europe/Istanbul.

| ID | Problem | Change | Result | Status |
|---|---|---|---|---|
| [PI-01](#pi-01--pull-requests-wait-in-review) | Pull requests wait in Review | Kanban policy v1.1 (PR #90) | Merge after approval improved; Review was over its limit less often, but one long breach remained | Evaluated on 28 Dec 2026; follow-up A7 proposed |
| [PI-02](#pi-02--ci-finds-problems-after-the-pull-request-is-opened) | CI finds problems after the pull request is opened | Step 1: rule for Spring wiring in CONTRIBUTING.md (PR #116). Step 2: rule for every code PR and a line in the PR template (#64) | Step 1: 3 of 7 PRs in its scope documented a full verify | Step 2: measurement in progress until 31 Dec 2026 |

## PI-01 – Pull requests wait in Review

### Before

Week 01 ([week-01.md](flow-metrics/week-01.md)): Review over its limit in 7 of 8 snapshots; longest approval → merge
waits #70: 37 h and #71: 41 h; new work was pulled while Review was over its limit (BL-44, BL-02, BL-07). 5 of 7 Done
items never entered In Progress, so cycle time was measurable for only 2 (BL-03, BL-04).

### Change

[Kanban policy v1.1](kanban-policy.md) (PR #90), in force since 19 Dec 2026 12:20 and agreed by all four members:

- No new item is pulled from Ready into In Progress while Review is over its limit (§4).
- The author merges the PR within 24 hours of the later of approval and green CI. After that, the reviewer may merge it
  (§6). The measure is defined in §7.
- Card discipline for Started, Completed and partial PRs (§2).

Raising the Review limit from 2 to 3 was discussed on 16 Dec. We kept 2, because the data showed PRs waiting for merge
and for review, not too small a limit.

### After

Sources: [week-02.md](flow-metrics/week-02.md) sections 4 and 6, and [week-03.md](flow-metrics/week-03.md) sections 4
and 6.

| Measure | Week 01 | Week 02 before v1.1 | Week 02 after v1.1 | Week 03 |
|---|---|---|---|---|
| Snapshots with Review over its limit | 7 of 8 | 3 of 6 | 0 of 3 | 0 of 13 |
| Time with Review over its limit | not calculated | 109.5 of 132.3 h (83 %) | 5.7 of 35.7 h (16 %) | 41.8 of 168 h (25 %) |
| Longest wait from the last approval to the merge | 41 h (#71) | 34.4 h (#86) | 0.4 h (#95), n = 2 | 16.6 h (#130), n = 39 |
| Longest wait from the later of approval and green CI to the merge (§7) | not reported | 21.4 h (#78) | 0.0 h, n = 2 | 16.3 h (#99), n = 39 |
| Items pulled into In Progress from Ready or Backlog while Review was over its limit | 3 | 4 of 6 | 0 of 3 | 0 of 28 |
| Done items with a measurable cycle time | 2 of 7 (29 %) | 9 of 12 (75 %, whole week) | | 32 of 37 (86 %) |

### Evaluation

**What improved.** In week 03, all 39 merged PRs met the 24-hour deadline measured from the later of approval and green
CI. We could measure cycle time for 32 of 37 completed items, up from 2 of 7 in week 01. Because some cards were moved
late, a measured time may cover only a part of the work. Of 28 moves from Ready or Backlog into In Progress, none
occurred while Review was over its limit.

**What remained unresolved.** Review was over its limit for 25 % of week 03, compared with 83 % before the policy change
and 16 % during the shorter period after it in week 02. One breach on 22–23 December lasted 39 hours and 56 minutes,
peaked at eight cards against a limit of two and makes up about 96 % of the time over the limit in week 03. Seven cards
moved directly from Backlog or Ready to Review while it was already over the limit. Our measure of new pulls missed
those moves. Two PRs (#103, #104) also waited more than 24 hours for a first review, even though both later met the
merge deadline.

**How far the data goes.** The periods have very different lengths (132.3, 35.7 and 168 hours), so they do not show a
lasting trend. The numbers show that the team followed the rules on merging and pulling. They do not show how much of
the improvement comes from policy v1.1 alone.

**The measure we chose first was weak.** No snapshot of week 03 shows the long breach, because none was taken in this
time. The status history of GitHub shows it. Since week 02 we therefore report the time over the limit.

**Follow-up.** Action A7 (at most two PRs of one author wait for a first review) is proposed in week-03.md section 8.

## PI-02 – CI finds problems after the pull request is opened

### Before

The CI run of PR #107 failed on 23 Dec (commit `2130ac4`, [run
51384905364](https://github.com/University-Help-Desk/it-helpdesk-system/actions/runs/51384905364)): the application
context did not load. The unit tests had passed locally, but the full `./mvnw verify` had not been run before the push
([DEF-01](defect-log.md), [CI failure diagnosis](../operations/ci-failures.md)).

### Step 1 – A rule for Spring wiring (25 Dec 2026)

PR #116 added a rule to CONTRIBUTING.md section 5: before pushing a change that touches Spring wiring, run the full
`./mvnw verify` with Docker, not only the unit tests.

**Code PRs with documented evidence of a successful full verify at opening**

| PRs | Before step 1 | After step 1 (provisional) |
|---|---|---|
| In the scope of the rule (Spring wiring changed) | 1 of 2 (#100; not #107) | **3 of 7** (#129, #130, #132; not #119, #123, #127, #135) |
| All code PRs | 7 of 12 (58 %) | 8 of 16 (50 %) |

**Commits tested by CI**

| Measure | Before step 1 | After step 1 (provisional) |
|---|---|---|
| Commits | 164 | 95 |
| Commits with a failed run | 1 | 7 |
| – failed on purpose (TDD-04, TDD-05: tests committed before the code) | 0 | 6 |
| – not planned | 1 (0.6 %; `2130ac4`, PR #107) | 1 (1.1 %; `c5438a6`, PR #135) |

**Result.** Four of the seven PRs in the scope of step 1 did not document a full verify, so the rule alone did not lead
to the evidence we wanted. #119 was opened less than four minutes after the rule was merged. PR #135 was in the scope,
because it added a controller and a service. Its error, however, was in a page template, a kind of error that the rule
did not name ([run 52095933084](https://github.com/University-Help-Desk/it-helpdesk-system/actions/runs/52095933084)).
The unit tests run before the push missed it, and CI caught it. With one unplanned failure in each period, the failure
rates cannot be compared in a meaningful way. Neither of the two errors reached `main`.

**My interpretation (Turhan).** Based on the rule, the PR template and the PR descriptions I reviewed, I identified one
gap in scope and two possible barriers to applying the rule. I have not confirmed these explanations with the team.

1. **Gap in scope.** Step 1 covered Spring wiring only. Errors in page templates were not mentioned.
2. **No reminder when a PR is opened.** The PR template asked for a test command without explicitly asking for a full
   verify result. I think this may have made the requirement easier to overlook.
3. **No way without local Docker.** The descriptions of #105, #123, #127 and #134 say that Docker was not running. Step
   1 did not explain how to use a successful CI run of the branch instead. I think this gap may have made it harder to
   provide the evidence before opening a PR.

### Method

- **Periods.** The first period starts on 9 Dec with the first CI run and ends immediately before PR #116 was merged (25
  Dec 12:37:03). The second starts at that moment and ends immediately before step 2 is merged. The figures are as of 28
  Dec 15:08 and are provisional. PRs are assigned by the time they were opened, commits by the start of their first CI
  run.
- **Commits.** We grouped 420 workflow runs by commit SHA (`headSha`; for a pull request run, this is the last commit of
  the branch) and identified 259 distinct commits. Each commit contributed once. No run was repeated, cancelled or
  skipped, no commit had both failed and successful runs, and no commit had runs in both periods.
- **Code PRs.** All 28 PRs from #81 to #142 that change `src/`, `scripts/`, `pom.xml` or the Docker files.
- **Spring wiring.** The PR changes a stereotype or bean annotation, or a constructor or injected field, of a class in
  `src/main` that Spring creates.
- **Evidence.** We counted a PR as documented when its description reported a successful full verify. For edited
  descriptions we checked all versions stored by GitHub; the classification is the same in every version. Missing
  documentation does not establish whether the developer ran the full build locally. The 13 PRs without this evidence
  were opened within one minute of their last push, so the CI run of that push had not finished either.

### Step 2 – A rule for every code PR and a line in the template (#64, in force from its merge)

Step 2 extends the check to all code PRs, asks for the evidence in the PR template and explicitly accepts a successful
CI run of the branch:

- CONTRIBUTING.md section 5: before opening a code PR, the author must obtain a successful full verify for the latest
  commit, either locally with Docker or through the CI run of the branch push. Failing commits used during TDD stay
  allowed on development branches.
- The PR template asks for this result, and the reviewer checklist checks it.
- The [test strategy](../testing/test-strategy.md) section 8 says the same.

Since all three changes are introduced together, the comparison cannot isolate the effect of any one change. The new
line in the template can also raise the documentation without changing how the team tests. We therefore report
documentation and failures separately.

### After step 2 (measurement in progress)

| Measure | Before step 2 (provisional) | After step 2 |
|---|---|---|
| Code PRs with documented evidence of a successful full verify at opening | 8 of 16 (50 %) | pending |
| Code PRs with an unplanned CI failure at or after opening | 1 of 16 (6 %; #135) | pending |

Check on 31 Dec 2026:

- Update the figures before step 2 to its real merge time.
- Use the same definition of a code PR, of the evidence and of an unplanned failure in both periods.
- Count CI failures on a branch before the PR is opened separately. They are the purpose of the rule, not a problem.
- Give numerator and denominator for every rate, and list CI runs that are still in progress.
- If no code PR was opened, write: "No eligible code PRs were opened during the observation period. The effectiveness of
  Step 2 could not be evaluated."

The project ends on 1 Jan 2027, so the sample will be small and the result is limited to the observed days.
