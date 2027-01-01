# Development Board Flow Log

Maintained by Turhan Gündüzoğlu.

This log records card moves, review delays, and what we do when a column goes over its work-in-progress (WIP) limit. Board snapshots are saved in this folder as `board-YYYY-MM-DDTHHMM.json`.

## Wednesday, 9 December 2026

| Time | Backlog | Ready | In Progress (limit 3) | Review (limit 2) | Done |
|------|--------:|------:|----------------------:|-----------------:|-----:|
| 16:11 | 68 | 0 | 0 | 1 | 0 |
| 16:17 | 66 | 0 | 0 | 3 | 0 |
| 16:50 | 52 | 14 | 0 | 3 | 0 |

The first snapshot is saved as `board-2026-12-09T1611.json`.

### 16:11–16:17 – Moving two cards to Review

Issues #22 and #44 were still in Backlog even though their pull requests (#68 and #69) were open. Issue #55 had moved to Review automatically through its link to PR #67. I thought the other two PRs were missing their `Closes` lines and asked Cem to add them. I checked this again at 18:02.

At 16:15, I moved #22 to Review, bringing the column to its limit of two cards. At 16:17, I moved #44 there as well so the board showed all three items waiting for review. One team member had opened all three PRs within a short time.

I suggested that Rıdvan review #67, Ahmet review #68, and I review #69. I reminded the team to bring Review back within its limit before starting new work.

### Around 16:45–17:06 – Selecting this week's work

I moved 14 cards from Backlog to Ready. In the table view, I mistook row numbers for issue numbers and picked three cards by mistake. I moved BL-42, BL-62, and BL-68 back to Backlog and moved BL-55, BL-56, and BL-59 to Ready. Next time, I’ll change the status from the card or issue page, where I can check the issue number.

At 17:06, I checked the Ready list with `gh`. It contained 14 cards: BL-01 through BL-05, BL-07, BL-13, BL-14, BL-16 through BL-18, BL-55, BL-56, and BL-59.

I left issues #20, #23, #25, #27, and #49 in Backlog. They depend on the Spring Boot work in #22 and can move to Ready once PR #68 is merged.

### 17:18–17:24 – Reviewing PR #69

I checked `ci.yml`, `test_summary.py`, and the README against the acceptance criteria for #44. The CI check passed. I left three comments.

- A new push can cancel a CI run before it records the failing test. [Comment on cancel-in-progress](https://github.com/University-Help-Desk/it-helpdesk-system/pull/69#discussion_r4857916706)
- CI does not run on a feature branch push before a PR is open, so we can miss the first failing run in a TDD cycle. [Comment on workflow triggers](https://github.com/University-Help-Desk/it-helpdesk-system/pull/69#discussion_r4857941817)
- I flagged a possible `IndexError` on line 30 of the test summary script. [Comment on the script](https://github.com/University-Help-Desk/it-helpdesk-system/pull/69#discussion_r4857966933)

I submitted the review as `COMMENTED`. I’ll check Cem’s response before reviewing the PR again. [Submitted review](https://github.com/University-Help-Desk/it-helpdesk-system/pull/69#pullrequestreview-6261982694)

### 18:02 – Checking the PR links

I checked both PR descriptions. The closing lines were already there, so my earlier request to Cem was unnecessary. I used `gh pr view` to check the target branches and linked issues.

| PR | Closing line | Target branch | Linked issues |
|----|--------------|---------------|--------------:|
| #68 | `Closes #22` | `chore/55-repository-standards` | 0 |
| #69 | `Closes #44` | `feat/22-walking-skeleton` | 0 |

The PRs were stacked. Each targeted the branch from the preceding PR, which explained why the closing lines had not linked the issues through the default branch. I’ll check the links again after #67 and #68 are merged.

### Evening activity – added on 10 December

The last snapshot on 9 December was at 18:11 (`board-2026-12-09T1811.json`). I did not take another one that evening. On 10 December, I used GitHub’s status history to check what happened after 18:11.

At 20:53, Ahmet moved BL-03 (#3) and BL-04 (#4) from Ready to In Progress. Review already had three cards against a limit of two. Source: `status-history-2026-12-10.txt`.

## Thursday, 10 December 2026

### 11:00 – Automatic card moves after PRs #67 and #68 merged

I reconstructed these moves from GitHub’s status history when I checked the board later that day.

| Time | Issue card | From | To | What changed |
|------|------------|------|----|--------------|
| 11:00:16 | BL-61 (#55) | Review | Done | PR #67 merged. |
| 11:00:42 | BL-22 (#22) | Review | Done | PR #68 merged. |
| 11:00:42 | BL-14 (#14) | Ready | Review | PR #71 became linked when its target branch changed to `main`. |
| 11:00:48 | BL-22 (#22) | Done | Review | A workflow moved the card back six seconds after it reached Done. |
| 11:00:56 | BL-05 (#5) | Ready | Review | PR #70 became linked when its target branch changed to `main`. |

The links on PRs #70 and #71 matched what I had found about stacked PRs the day before. I’ll check the board workflows under BL-55 to find out why #22 returned to Review. If I confirm a workflow problem, I’ll record it in the defect log (BL-59).

Sources: `status-history-2026-12-10.txt` and `board-2026-12-10T1312.json`.

### 13:12 – Five issues skipped In Progress

The status history showed no move to In Progress for five issues. Work on BL-61, BL-22, and BL-45 had started on 8 December, before we began using the board. BL-05 and BL-14 moved straight from Ready to Review when their PRs became linked.

We normally measure cycle time from the first move to In Progress. For these five issues, I’ll use the first commit on each branch as the start time and mark the result as an exception. I’ll also add a rule to the Kanban policy (BL-56): move the card to In Progress and set its **Started** field before creating the branch.

Source: `status-history-2026-12-10.txt`.

### 13:12 – PRs appeared as separate cards

I compared the 18:11 snapshot from 9 December with today’s 13:12 snapshot. The board was adding each PR as a separate card. PRs #70 and #71 appeared in Backlog, and PRs #67 and #68 appeared in Done. Counting those cards alongside their issues would count the same work twice.

From this check onward, I’ll count only issue cards in board metrics. I’ll update the auto-add workflow under BL-55 so it adds issues only.

Sources: `board-2026-12-09T1811.json` and `board-2026-12-10T1312.json`.

### 13:16–13:19 – Correcting the board

I moved BL-22 (#22) from Review back to Done because PR #68 had merged. That also cleared the dependency for BL-20, BL-23, BL-25, BL-27, and BL-44, so I moved those five cards to Ready.

| Time | Backlog | Ready | In Progress (limit 3) | Review (limit 2) | Done |
|------|--------:|------:|----------------------:|-----------------:|-----:|
| 13:19 | 44 | 15 | 2 | 3 | 2 |

This count includes issue cards only. Review first went over its limit on the afternoon of 9 December. The 10 December notes give 16:16 as the start, while the original flow log records the third card at 16:17. After the automatic moves at 11:00, Review reached four cards. Moving #22 to Done brought it back to three, still one over the limit.

The next step is to follow up on the reviews for PRs #69, #70, and #71 before pulling new work from Ready.

Source: `board-2026-12-10T1319.json`.

### 13:45 – Message to the team

I reminded the team to move each card to In Progress and set its **Started** field before creating a branch. I also pointed out that Review had three cards against a limit of two and asked who could review PRs #70 and #71.

### 14:03 – Approving PR #69 after the CI fixes

At 10:59, Cem addressed all three points from my 9 December review in commit `bcc1be6`. I checked the changes, replied to each review thread, and marked all three as resolved. I approved PR #69 at 14:03. [First review](https://github.com/University-Help-Desk/it-helpdesk-system/pull/69#pullrequestreview-6261982694) · [Fix commit](https://github.com/University-Help-Desk/it-helpdesk-system/commit/bcc1be6) · [Approval](https://github.com/University-Help-Desk/it-helpdesk-system/pull/69#pullrequestreview-6278526865)

Two of the fixes help us keep evidence of the RED step in TDD. Previously, a new push could cancel a run before it recorded the failing test, and a branch push before a PR was open had no CI run at all. CI now runs on every branch push. Cem also removed the concurrency group, so a later push no longer cancels an earlier run. The third fix was in `test_summary.py`, which now handles an empty failure message.

This gives us an example for section 9 of the assignment. The review identified a gap in our TDD evidence and led to a change in the pipeline. We can use it as a candidate process improvement.

Cem’s next step is to merge PR #69. After the merge, I’ll check whether BL-45 (issue #44) moves from Review to Done automatically.

### 17:36–17:41 – Reviewing PR #71 (BL-14 risk register)

I checked `risk-register.md` against the acceptance criteria for issue #14 and agreed to take ownership of RISK-02, RISK-06, and RISK-08. I left four line comments and requested changes at 17:41. [Submitted review](https://github.com/University-Help-Desk/it-helpdesk-system/pull/71#pullrequestreview-6281922033)

- **RISK-03.** PR #69 changed how CI handles new pushes. A later push no longer cancels an earlier run, so I asked Rıdvan to update the mitigation. [Review comment](https://github.com/University-Help-Desk/it-helpdesk-system/pull/71#discussion_r4873994664)
- **RISK-08.** Review had already exceeded its two-card limit on 9 December. I asked Rıdvan to record the breach as something we had observed. [Review comment](https://github.com/University-Help-Desk/it-helpdesk-system/pull/71#discussion_r4874008890)
- **RISK-10.** The stacked PRs covered by this entry had already merged, so I asked him to update the risk status. [Review comment](https://github.com/University-Help-Desk/it-helpdesk-system/pull/71#discussion_r4874016968)
- **RISK-02.** PRs #70 and #71 opened before CI reached `main`, and neither had a CI run. PR #71 still showed zero checks when I reviewed it. I asked Rıdvan to use **Update branch** so CI could run before the merge. [Review comment](https://github.com/University-Help-Desk/it-helpdesk-system/pull/71#discussion_r4874038866)

Once Rıdvan updates the register and the branch, I’ll review #71 again and approve it if the comments are addressed and CI passes. In the weekly flow report, I’ll check whether any PRs merged without a passing CI run.

### 17:50–18:02 – Reviewing PR #70 (BL-05, ELI-02 document analysis)

I reviewed ELI-02 against the acceptance criteria for issue #5. On 10 December, I spot-checked the Manchester and Cornell sources and used the Michigan source to cross-check F-08. I left four line comments and requested changes at 18:02. [Submitted review](https://github.com/University-Help-Desk/it-helpdesk-system/pull/70#pullrequestreview-6282277803)

- **Manchester (S1).** Both the `www` and `www2` links returned “Page not found” when I opened them. [Comment on the broken links](https://github.com/University-Help-Desk/it-helpdesk-system/pull/70#discussion_r4874282990)
- **Cornell (S2) and Michigan (S5).** Cornell confirmed F-10 (a ticket closes automatically seven days after it is resolved) and F-11 (it can be reopened within seven days). For F-08, Cornell lists “Paused” for “Waiting on Customer” only in the crossed-out SLA columns, which section 2 says are no longer used. I checked Michigan’s page separately. It explicitly excludes time spent waiting for a customer response, which supports F-08. [Comment on the evidence for F-08](https://github.com/University-Help-Desk/it-helpdesk-system/pull/70#discussion_r4874300420)
- **AI log.** The log did not say how the AI-drafted source list had been verified. I asked for that check to be documented. [Comment on verification](https://github.com/University-Help-Desk/it-helpdesk-system/pull/70#discussion_r4874354986)
- **Section 8.** I left a follow-up comment on this section. [Section 8 comment](https://github.com/University-Help-Desk/it-helpdesk-system/pull/70#discussion_r4874378505)

Both sources in my spot-check had an issue, so I asked for the full source list to be checked before merge. PR #70 also showed zero CI checks, the same gap I saw on #71. Rıdvan will address the review comments and use **Update branch** to trigger CI. I’ll review the PR again after those updates.

### 18:32 – AI use logged

I added a comment to issue #60 documenting my AI use on 9 and 10 December. For each entry, I noted what I used AI for, how I checked the output, and what I corrected. [Comment on issue #60](https://github.com/University-Help-Desk/it-helpdesk-system/issues/60#issuecomment-7591208162)

Review was at its two-card limit (2/2), so I held off on opening my first PR. Once either PR #70 or PR #71 is merged, I’ll open my first PR and add those entries to `docs/process/ai-assistance-log.md`.

### 19:28 – Approving PR #71 (BL-14 risk register)

Rıdvan updated RISK-02, RISK-03, RISK-08, and RISK-10 in commit `9bf04ed`. He also updated the branch, and CI ran. I checked the changes, replied to all four threads, resolved them, and approved the PR. One date still needs correcting: RISK-04 lists the interview as 11 December, but PR #74 records that it took place on 9 December. I left that as a non-blocking note. [Approval of PR #71](https://github.com/University-Help-Desk/it-helpdesk-system/pull/71#pullrequestreview-6283948499)

### 23:33 – Approving PR #70 (BL-05 document analysis)

Rıdvan addressed all four comments in commit `dc04c84`. He replaced the broken Manchester source (S1) with Saint Louis University, removed Cornell (S2) from F-08, documented the verification in the AI log, and completed section 8 using ELI-01.

I opened the new S1 page myself and checked two rows. Emergency listed 15 minutes and 2 hours, and Low listed 1 day and 5 days. I approved #70 after that check. I asked Rıdvan to merge #74 first because section 8 refers to ELI-01 IDs introduced in #74. [Approval of PR #70](https://github.com/University-Help-Desk/it-helpdesk-system/pull/70#pullrequestreview-6287788986)

### End of day – 10 December

The 23:33 snapshot counts issue cards only. Source: `board-2026-12-10T2333.json`.

| Time | Backlog | Ready | In Progress (limit 3) | Review (limit 2) | Done |
|------|--------:|------:|----------------------:|-----------------:|-----:|
| 23:33 | 44 | 15 | 0 | 4 | 3 |

Review reached 4/2 around 11:00 and stayed there until the 13:16 correction. It stood at 3/2 at 13:19 and 2/2 at 18:32. After PRs #73 and #74 opened, it reached 4/2 again. At the end of the day, #70, #71, and #73 were approved and waiting to be merged. PR #74 still needed a reviewer.

Three issues reached Done today: BL-61 (#55), BL-22 (#22), and BL-45 (#44). I finished my reviews of #69, #71, and #70. I approved #69 at 14:03. For #71 and #70, I requested changes first and approved each PR after checking the fixes.

Two process changes came out of today's work. With #69, every branch push gets a CI run and later pushes no longer cancel earlier runs. In #72, Cem updated the board workflow to stop adding PRs as separate cards and added a line to the flow report for deviations from the team's process.

### Follow-up for 11 December

- Check which PRs have merged, including whether #74 merged before #70.
- Open my first PR to add the flow log and my AI assistance entries to the repository once there is room in Review.
- Update the Kanban policy (BL-56) to say when to move a card to In Progress (before creating the branch) and who merges an approved PR (its author).
- Check why the board workflow moved issue #22 from Done back to Review (BL-55) and follow up in the defect log.

## Friday, 11 December 2026

### 22:55 – Three Review items waiting on Rıdvan

| Time | Backlog | Ready | In Progress (limit 3) | Review (limit 2) | Done |
|------|--------:|------:|----------------------:|-----------------:|-----:|
| 22:55 | 43 | 14 | 2 | 3 | 4 |

The snapshot counts issue cards only. This was the first snapshot since 23:33 on 10 December. I took it at 22:55. Snapshot: `board-2026-12-11T2255.json`.

Ahmet merged PR #73, and BL-03 reached Done. PR #72 also merged, so the board no longer adds PRs as separate cards.

Cem pulled BL-44 and Ahmet pulled BL-02 into In Progress while Review was over its two-card limit. Both moves met the written rule for leaving Ready: In Progress had room under its three-card limit. The policy gap is that the rule does not say when to pause new work because Review is full.

All three items in Review needed an action from Rıdvan. This is the delay we recorded as RISK-08.

| PR | What was pending at the evening check |
|----|----------------------------------------|
| #71 | I approved it at 19:28 on 10 December. It was waiting for Rıdvan to merge it. |
| #74 | The review request went out at 15:25 on 10 December. The 24-hour review window had passed. |
| #70 | I approved it at 23:33 on 10 December. Its section 8 refers to IDs in #74, so Rıdvan needs to merge #74 before merging #70. |

I commented on #74 and messaged Rıdvan directly. Under section 9.1 of the policy, I’ll take over the review on 12 December unless he starts it first.

## Saturday, 12 December 2026

### Merge times from GitHub history

| Merged | PR | Work | Merged by |
|--------|----|------|-----------|
| 11 Dec 08:05 | #73 | BL-03 | Ahmet |
| 11 Dec 13:57 | #72 | Flow report template and issues-only board | Cem |
| 12 Dec 12:31 | #71 | BL-14 risk register | Rıdvan |
| 12 Dec 12:33 | #70 | BL-05 document analysis | Rıdvan |
| 12 Dec 13:30 | #74 | BL-04 stakeholder interview | Ahmet |

I approved #71 on 10 December at 19:28. It waited 41 hours and 3 minutes for merge. I approved #70 the same day at 23:33, exactly 37 hours before it merged.

We had agreed to merge #74 first because section 8 of #70 refers to ELI-01 IDs introduced in #74. In practice, #70 merged first. For 57 minutes those references had no matching IDs on `main`. The merge of #74 resolved them, and I recorded no further impact.

### 13:34 – Board snapshot

| Time | Backlog | Ready | In Progress (limit 3) | Review (limit 2) | Done |
|------|--------:|------:|----------------------:|-----------------:|-----:|
| 13:34 | 42 | 13 | 1 | 3 | 7 |

The snapshot counts issue cards only. Rıdvan opened PRs #76 and #77 at 12:40 and 12:43, respectively. Ahmet opened #78 at 13:30. At 13:34, Review was one card over its limit. Source: `board-2026-12-12T1334.json`.

### 13:46–14:09 – Reviewing PR #76 (BL-08, FS-01 ticket transitions)

I left four line comments and requested changes at 14:09. The blocking issue was the PR description: `Closes #8` would close the whole issue when FS-01 merged. Issue #8 also covers FS-02, which I still need to write. [Submitted review](https://github.com/University-Help-Desk/it-helpdesk-system/pull/76#pullrequestreview-6312461759)

- FS-01 leaves one case open: if T-05 closes a ticket, can T-08 reopen it? I asked Rıdvan to record the assumption as A-06 and put the question to the client. [T-08 comment](https://github.com/University-Help-Desk/it-helpdesk-system/pull/76#discussion_r4898166258)
- We still need to define what happens to the SLA clock when a ticket reopens. I’ll cover that rule in FS-02. [Comment on FS-01 and FS-02 responsibilities](https://github.com/University-Help-Desk/it-helpdesk-system/pull/76#discussion_r4898177417)
- For simultaneous updates to the same ticket, I suggested optimistic locking using the version column planned in BL-20. [Concurrency comment](https://github.com/University-Help-Desk/it-helpdesk-system/pull/76#discussion_r4898216856)
- I also left a comment on the AI assistance log. [AI log comment](https://github.com/University-Help-Desk/it-helpdesk-system/pull/76#discussion_r4898221112)

### 14:18–14:24 – Reviewing PR #77 (BL-18 state diagram)

I checked that the diagram rendered and compared each transition with FS-01. I left two line comments. T-04 was missing the assignee as an actor, so I asked for that mismatch to be corrected. I also suggested an optional guard on the final transition from `Closed` to `[*]`. [T-04 comment](https://github.com/University-Help-Desk/it-helpdesk-system/pull/77#discussion_r4898266164) · [Final transition comment](https://github.com/University-Help-Desk/it-helpdesk-system/pull/77#discussion_r4898275547)

I requested changes at 14:24 and asked for #76 to merge first. The answer to the T-05/T-08 reopening question may change the diagram. [Submitted review](https://github.com/University-Help-Desk/it-helpdesk-system/pull/77#pullrequestreview-6312576664)

## Sunday, 13 December 2026

### 19:17 – Board snapshot

In Progress had two cards against a limit of three. Review had three cards, one over its limit of two. Done still had seven cards. No issue reached Done today. Snapshot: `board-2026-12-13T1917.json`.

### 19:20 – Starting the weekly flow report

I opened issue #79 for the weekly flow report, moved it from Backlog to Ready and then to In Progress, and set **Started** to `2026-12-13`.

I ran `flow_report.py` for the week. Throughput was seven issues. I could measure cycle time for two of those seven, and their median cycle time was 2.1 days. Review was over its two-card limit in seven of the eight snapshots. All eight PRs merged during the week had been approved.

### 20:15 – Opening PR #80

I opened PR #80 with the Week 01 flow report, the flow log, the raw data, and my AI assistance log entries. CI passed, and the board automatically moved issue #79 to Review. Cem was assigned as the reviewer.

## Monday, 14 December 2026

### P2 review rotation

The second review period (P2) started today. PRs opened during P1 keep their original reviewer. For new PRs, we use the following assignments.

| PR author | Reviewer |
|-----------|----------|
| Ahmet | Turhan |
| Cem | Rıdvan |
| Rıdvan | Cem |
| Turhan | Ahmet |

### 20:50–20:59 – Approving PRs #76 and #77

I checked Rıdvan’s fixes and approved #76 (FS-01 ticket transitions) and #77 (state diagram). I asked him to merge #76 first so the transition rules are in place before the diagram is merged. I also asked him to fill in the **Completed** date on each card after its PR is merged.

### Updating PR #80 after review

Cem requested three changes to the weekly flow report PR. I addressed all three in commit `6515198`, replied to his feedback, and requested another review from him.

### 21:06 – Board snapshot

| Backlog | Ready | In Progress (limit 3) | Review (limit 2) | Done |
|--------:|------:|----------------------:|-----------------:|-----:|
| 42 | 12 | 2 | 4 | 7 |

Snapshot: `board-2026-12-14T2106.json`.

## Tuesday, 15 December 2026

### 15:31 – Merging the Week 01 flow report

I resolved a conflict with PR #78 in `ai-assistance-log.md` and merged PR #80 at 15:31. Issue #79 reached Done. Its **Started** date was 13 December and its **Completed** date was 15 December, giving a cycle time of two days.

### Other merges and board moves

Cem opened PR #81 for BL-44 while Review was at its two-card limit. This brought Review to 3/2. Issue #49 had no comment documenting the breach. PR #81 merged later that day.

Rıdvan merged PR #76 (FS-01) and PR #77 (BL-18 state diagram). BL-18 reached Done. BL-08 still had FS-02 outstanding.

Two of Rıdvan’s cards went straight to Review. BL-15 moved from Backlog, skipping both Ready and In Progress. BL-16 moved from Ready, skipping In Progress. Review was over its limit again, with BL-08, BL-15, and BL-16 in the column.

### 19:10–19:19 – Board snapshot before starting FS-02

I took the snapshot while all three cards were still in Review. Afterwards, I moved BL-08 from Review to In Progress to work on FS-02, set its **Started** date to 15 December, and added a comment to the card. After the move, Review was at 2/2 and In Progress was at 2/3.

### 19:34 – Opening PR #84 for FS-02

I opened PR #84 for FS-02 with `Closes #8` in the description and requested a review from Ahmet. The board automatically moved BL-08 from In Progress to Review. That brought Review to three cards against a limit of two, so I recorded the breach in a comment on issue #8.

## Wednesday, 16 December 2026

### 19:36 – Review over its limit and In Progress full

I checked the board directly. Review had four cards against a limit of two (BL-07, BL-08, BL-15, and BL-16). In Progress was full at 3/3 (BL-10, BL-17, and BL-27). I did not take a snapshot at this time. With In Progress full, I focused on reviewing Ahmet’s PRs #85 and #88.

The team asked about raising the Review limit from two to three. I suggested keeping the current limit for the rest of the week and including the proposal, with board data, alongside A1–A4 in the Kanban policy v1.1 PR.

### 19:40–19:41 – Merging PR #84 (FS-02)

At 19:40, I replied to Ahmet’s non-blocking question about what should happen to `campusWideOutage` after a priority change. The rule still needs a decision in DT-01 (#9) and a boundary case in the TDD-04 list (#31).

At 19:41, I merged PR #84. Its `Closes #8` line closed the issue, and BL-08 moved to Done and stayed there. Its **Started** date was 15 December and its **Completed** date was 16 December, giving a cycle time of one day.

### Other merges and reviews

Cem reviewed Rıdvan’s PRs #82 (BL-15) and #83 (BL-16). Both merged on 16 December, and both cards reached Done.

**PR #85 – Requirements catalog (BL-07).** I reviewed Ahmet’s PR under the P2 rotation and requested six changes: resolve the AI log merge conflict, clarify when the SR-13 clock starts, clarify the two priorities in SR-15, fix the NFR-02 test link, revise the SR-11 wording about locking, and update the FS-02 references. Ahmet addressed all six. I approved the PR, Ahmet merged it, and BL-07 reached Done.

BL-07 already had 16 December in its **Completed** field while it was still in Review. The date matched the eventual merge date, but it had been entered early. Ahmet also filled in the missing assignee on issue #7.

**PR #88 – Scenarios SC-01 through SC-03 (BL-10).** I asked Ahmet to make the SC-03 concurrent-update case concrete, clarify whether E-01 or E-02 applies at SC-02 step 1, define how E-03 applies to reassignment at SC-02 step 4, and sync the branch with `main`. He addressed all four points. I approved the PR, and Ahmet merged it. BL-10 reached Done with both **Started** and **Completed** set to 16 December.

### Open PRs and CP2 status

Rıdvan opened #86 (TDD-03, BL-27) and #87 (BL-17), with Cem assigned to review both. Both PR descriptions say Review was over its limit when they opened. I found no comment documenting the breach on issue #27 or #17.

PR #86 contains the project’s first domain code and first TDD cycle. Its description uses `Refs #27`, so I expect BL-27 to stay in Review after the merge. The next step will be to move it back to In Progress for the second half of the work, as we did with BL-08.

GitHub showed CP2 as 47% complete and three days past its internal due date. DEC-001 was still open.

### 21:11 – Board snapshot

| Backlog | Ready | In Progress (limit 3) | Review (limit 2) | Done |
|--------:|------:|----------------------:|-----------------:|-----:|
| 38 | 10 | 1 | 2 | 16 |

BL-12 was the only card in In Progress. BL-17 and BL-27 were in Review, with PRs #87 and #86 waiting for Cem. This was the first snapshot this week with Review within its two-card limit. The snapshot is saved as `board-2026-12-16T2111.json`.

## Thursday, 17 December 2026

### 18:53–18:56 – Board check and review reminder

At 18:53, the board matched the 21:11 snapshot from 16 December. In Progress was at 1/3 (BL-12), Review was at 2/2 (BL-17, PR #87, and BL-27, PR #86), and Done had 16 cards. I saved the 18:56 snapshot as `board-2026-12-17T1856.json`.

PRs #86 (TDD-03) and #87 had been waiting for Cem’s review since about 19:50 on 16 December. The 24-hour review window under policy §9.1 was due to end around 19:50 today. I sent Cem a reminder and planned to take over one review if he had not started either by 21:00.

### 18:59–19:03 – Starting issue #89

At 18:59, I opened issue #89 for Kanban policy v1.1 and the PI-01 action, with `Refs #64`. At 19:00, I moved the card from Backlog to Ready and then to In Progress. I entered 17 December for **Started**, **Must** for priority, **S** for size, and **CC-43** and **CC-03** as the requirement IDs.

At 19:03, the card panel still showed Backlog. I selected In Progress again so that Started, Priority, and Size would save. I checked the card history and found no extra status change. I noted the UI issue for the defect log (#63), alongside the earlier case where #22 moved from Done back to Review.

### 19:16–19:18 – Updating the policy and PI-01

Before uploading the files, I addressed four points from a second review of the draft. I made sections 2 and 4 consistent about what to do when Review is full, explained why cycle time could be measured for only two of the seven completed items, revised the median claim given that sample size, and added the effective date. I also corrected “7 of 7” to “5 of 7”.

At 19:16, I uploaded `kanban-policy.md` (v1.1) and `process-improvements.md` (PI-01) to the `docs/89-kanban-policy-v1.1` branch. At 19:18, I logged my AI assistance for 17 December.

### 19:27–19:30 – Opening PR #90 and recording the WIP breach

At 19:27, I opened PR #90 with `Closes #89` and `Refs #64` in the description. I requested Ahmet’s review under the P2 rotation and asked Cem and Rıdvan to record their agreement in the PR. My proposal was to keep the Review limit at two.

At 19:27, the board automatically moved #89 from In Progress to Review. Review went from 2/2 to 3/2 with BL-17, BL-27, and #89. At 19:30, I recorded the breach in a comment on #89. I’ll wait until Review is back within its two-card limit before pulling new work.

## Friday, 18 December 2026

### 00:06–00:08 – Reviews of #86 and #87 and agreement on #90

| PR | Review requested | Cem’s review on 18 December | Time to review |
|----|------------------|-----------------------------|----------------|
| #86 (TDD-03) | 16 Dec, 19:48 | 00:06:42 – Approved, with two AI log fixes required before merge | About 28 h 19 min |
| #87 (BL-17) | 16 Dec, 19:53 | 00:06:44 – Requested changes | About 28 h 13 min |

Both reviews exceeded the 24-hour window in policy §9.1. I missed my planned 21:00 check on 17 December, and nobody took over either review. On #87, Cem flagged two things to fix. The SD-2 introduction lists three failure outcomes while the diagram shows five, and the AI log entry is incomplete.

At 00:08, Cem wrote “Agree to v1.1” on PR #90.

### 19:39–19:40 – Policy approval and PR #91

At 19:39, Ahmet approved #90, wrote “Agree to v1.1” and agreed to keep the Review limit at two. Rıdvan’s agreement was still pending.

One minute later, Ahmet opened PR #91 for BL-12, covering the requirements change process and change log. He requested my review under the P2 rotation. The board automatically moved BL-12 to Review. It had been in In Progress since 16 December at 20:03.

### 23:34 – Board snapshot

Classes and a power cut kept me away until 23:30. I had no board activity before then.

| Backlog | Ready | In Progress (limit 3) | Review (limit 2) | Done |
|--------:|------:|----------------------:|-----------------:|-----:|
| 38 | 9 | 1 | 4 | 16 |

Review had grown from three cards on 17 December to four: BL-17 (PR #87), BL-27 (PR #86), issue #89 (PR #90) and BL-12 (PR #91). Done had stayed at 16 since 16 December.

### 23:38 – Approving PR #91

I checked the change log template, its columns, the versioning rules and the requirement to record only actual changes against issue #12. I left three non-blocking notes:

- The baseline lists DT-01 before it exists.
- The process needs a rule for changes that arrive before the baseline is set.
- The process should clarify how CHG issues are tracked as board work items.

I approved #91 three hours and 58 minutes after Ahmet requested the review and told him he could merge it.

### 23:40 – Following up on #86 and #90

About 23 hours and 34 minutes had passed since Cem approved #86. The merge was still waiting on the two required AI log fixes. The proposed 24-hour merge rule in v1.1 had yet to take effect.

I asked Rıdvan to push the fixes and merge #86, and to record his agreement on #90.

## Saturday, 19 December 2026

### 10:22–10:32 – Final agreement on v1.1 and merge of PR #86

At 10:22, Rıdvan opened PR #92 for SRS v1.0 (BL-13) and requested Cem’s review. At 10:24, he wrote “Agree to v1.1” on #90. All four team members had now agreed to the policy.

At 10:28, Rıdvan pushed the two AI log fixes Cem had requested on #86 (TDD-03). He merged it at 10:32, 34 hours and 26 minutes after Cem’s approval on 18 December at 00:06. The PR used `Refs #27`. At 10:32, BL-27 returned to In Progress for the second half of the work.

### 12:11–12:28 – Kanban policy v1.1 takes effect

At 12:11, I committed the four agreements in §10 and the effective date on the #90 branch. I also marked PI-01 as agreed. At the same time, Ahmet merged #91, 12 hours and 33 minutes after my approval on 18 December at 23:38. BL-12 reached Done.

At 12:15, I resolved the AI log conflict on #90 and kept both entries, including Ahmet’s row for #91. At 12:17, Ahmet opened #93 for TDD-01 (`Refs #23`) and requested my review.

I merged #90 at **12:20**. Kanban policy v1.1 took effect and the PI-01 “after” measurement began at that time. Issue #89 reached Done at 12:20. It started on 17 December and finished on 19 December, giving a cycle time of two days. Issue #64 stays open for the follow-up measurement.

At 12:28, BL-23 moved from Ready to In Progress, 11 minutes after #93 opened. Section 2 calls for moving the card before creating the branch. I noted the timing for the Week 02 report.

### 12:59–13:06 – Board check and start of DT-01

I checked the WIP limits before pulling new work. The counts below come from `board-2026-12-19T1259.json`.

| Time | Backlog | Ready | In Progress (limit 3) | Review (limit 2) | Done |
|------|--------:|------:|----------------------:|-----------------:|-----:|
| 12:59 | 38 | 8 | 2 | 2 | 18 |

At 13:01, I created issue #94 for the Week 02 flow report. I moved it to Ready at 13:04. I’ll start writing after the week ends.

I moved BL-09 (DT-01, issue #9) from Backlog to Ready at 13:06:36, then to In Progress at 13:06:57. I set **Started** to 19 December. In Progress reached 3/3.

The issue headers on #94, #9 and #20 showed “Todo”, although our board has no column with that name. The project panel and timeline showed the correct states. I noted this for the defect log (#63) alongside the similar display issue on #89.

### 13:18–13:23 – Opening PR #95 for DT-01

Before pushing DT-01, I addressed four points from a second review of the draft. I resolved the conflict between R2 and R7 for a paused ticket, added the missing rule for clearing the outage flag, revised the coverage explanation and changed the wording to “each unmet deadline”.

I pushed DT-01 at 13:18 and the AI log entry at 13:20. At 13:22, I opened PR #95 with `Closes #9` and requested Ahmet’s review under the P2 rotation. The board automatically moved #9 to Review, bringing the column to 3/2. At 13:23, I documented the breach on #9 and updated the card’s **Requirement IDs** to CC-15, SR-04, SR-13 and SR-14 from the catalog.

### Afternoon–18:54 – Reviewing and merging PR #93

When Ahmet asked me to review #93, I initially told him that the WIP limit prevented me from reviewing it. I corrected my message. Under v1.1, we pause pulling new work and help review open PRs when Review is over its limit.

PR #93 used `Refs #23`, so the board left BL-23 in In Progress. At 18:40, Ahmet moved it to Review by hand. I noted a gap for the Week 02 report. Our automatic move to Review works with closing keywords such as `Closes` and `Fixes`. For a PR using `Refs`, someone needs to move the card while the PR is open.

At 18:42, Ahmet approved #95. At 18:46, I reviewed #93, my first code review. I checked SR-01 through SR-03, the TDD-01 tags and the RED evidence, then requested three boundary tests. Ahmet pushed them at 18:48. I approved #93 at 18:53, and he merged it at 18:54, 23 seconds after approval.

### 18:55–19:12 – Completing DT-01 and picking up the BL-23 dependency

At 18:55, BL-23 returned to In Progress. It showed me as the assignee from 18:56. The card received the `blocked` label at 18:59, and a 19:01 comment identified the dependency as “blocked by #20”, my work item.

At 19:03, I resolved the AI log conflict on #95, keeping both entries, including Ahmet’s row for #93. I merged #95 at 19:05, 23 minutes after approval. Issue #9 moved to Done at 19:05:03 and stayed there. Its **Started** and **Completed** dates were both 19 December, giving a cycle time of zero calendar days.

At 19:06, Ahmet set the BL-23 assignee back to himself. At 19:12, I moved BL-20 (#20) from Ready to In Progress and set **Started** to 19 December so I could work on the dependency. In Progress was full at 3/3 with BL-20, BL-23 (blocked) and BL-27.

### 19:12–22:56 – Local setup for BL-20

With Docker running, I ran `git pull`, which fast-forwarded my checkout from `14d0385` to `505699b`. I created the branch `feat/20-BL-20-initial-schema` and ran `./mvnw verify`. The baseline build returned `BUILD SUCCESS`.

I checked the Spring Boot 4.2 dependency names on `start.spring.io` and added nine dependencies to `pom.xml` (+44 lines). The project compiled with those changes. At 22:56, I committed them locally as `431f233`. The commit was still unpushed. The existing tests will need a database, and my next step is to configure Testcontainers.

## Sunday, 20 December 2026

### 13:37–13:55 – Board check and review of #87

| Time | Backlog | Ready | In Progress (limit 3) | Review (limit 2) | Done | Snapshot |
|------|--------:|------:|----------------------:|-----------------:|-----:|----------|
| 13:37 | 37 | 8 | 3 | 2 | 19 | `board-2026-12-20T1337.json` |

Both cards in Review belonged to Rıdvan and were waiting for Cem. At 13:43, I took over #87 (BL-17). I requested changes at 13:55 because the note in SD-1 did not render on GitHub.

I gave the wrong reason for taking over. I had misread the P3 rotation. From 20 to 25 December, I review Cem’s PRs and Rıdvan reviews mine.

### 23:34 – First review of #92

Cem requested changes on #92 (BL-13), 37 hours and 12 minutes after the request on 19 December at 10:22. The policy gives the reviewer 24 hours to start.

## Monday, 21 December 2026

### 07:35–20:01 – Fixes and merges for #87 and #92

Rıdvan pushed fixes for both PRs at 07:35 and requested another review at 07:36. I approved #87 at 08:16. Rıdvan merged it at 19:31, about 11 hours and 16 minutes after approval. BL-17 reached Done at 19:32.

Cem approved #92 at 19:38. Rıdvan merged it 23 minutes later, at 20:01, and BL-13 reached Done. By 20:08, Review was empty.

| Time | Backlog | Ready | In Progress (limit 3) | Review (limit 2) | Done | Snapshot |
|------|--------:|------:|----------------------:|-----------------:|-----:|----------|
| 20:08 | 37 | 8 | 3 | 0 | 21 | `board-2026-12-21T2008.json` |
| 21:01 | 37 | 8 | 2 | 1 | 21 | `board-2026-12-21T2101.json` |

### 20:20–23:34 – BL-20 implementation and review

I committed the Testcontainers setup at 20:20, the V1 schema at 20:34, and the persistence code and IT-01 test at 20:40. I also merged `main` into the branch at 20:40. I opened #96 at 20:55, and the board moved BL-20 to Review at 20:56.

Cem requested changes at 21:06, 11 minutes after I opened the PR. I committed the fixes at 22:05 and requested another review at 22:18. Cem approved at 23:34. Under P3, Rıdvan was my assigned reviewer. I documented the deviation on #96.

## Tuesday, 22 December 2026

### 00:40–00:52 – Merging #96 and unblocking BL-23

| Time | Backlog | Ready | In Progress (limit 3) | Review (limit 2) | Done | Snapshot |
|------|--------:|------:|----------------------:|-----------------:|-----:|----------|
| 00:40 | 36 | 8 | 2 | 2 | 21 | `board-2026-12-22T0040.json` |

This was my only snapshot on 22 December. I reconstructed the later Review counts from the card history on GitHub.

Cem opened five PRs (#97–#101) between 00:40 and 00:46. At 00:45, I merged #96, about 1 hour and 10 minutes after approval. BL-20 reached Done at 00:45. It started on 19 December, giving a cycle time of three calendar days. This cleared the dependency blocking BL-23. At 00:52, I corrected the rotation error in a comment on #96.

### Review column on 22 December

| Time | Card move | Cards in Review (limit 2) |
|------|-----------|--------------------------:|
| 00:40 | BL-19 (#19) entered Review | 2 |
| 00:41 | BL-39 (#40) entered Review | 3 |
| 00:44 | BL-26 (#26) entered Review | 4 |
| 00:45 | BL-20 (#20) moved to Done | 3 |
| 15:02 | BL-62 (#65) entered Review | 4 |
| 15:02 | BL-06 (#6) entered Review | 5 |
| 17:59 | BL-27 (#27) entered Review | 6 |
| 19:32 | BL-25 (#25) entered Review | 7 |
| 19:32 | BL-47 (#46) entered Review | 8 |
| 20:09 | BL-19 (#19) moved to Done | 7 |
| 20:28 | BL-39 (#40) moved to Done | 6 |
| 21:25 | BL-01 (#1) entered Review | 7 |

BL-19, BL-39, BL-26, BL-62, BL-25 and BL-47 skipped In Progress. BL-06 and BL-01 went directly from Ready to Review. PRs #100 and #101 used `Refs`, so their cards had to be moved manually. That happened at 19:32, almost 19 hours after the PRs opened, bringing Review to 8/2.

I found breach comments on #27 at 17:59, on #25 and #46 at 19:31, on #40 at 19:39, and on #1 at 21:26. I found none on #19 or #26.

### 01:08–22:07 – Reviewing Cem’s PRs

While Review was over its limit, I worked on open reviews and held off on pulling new work. I requested changes on #97 at 01:08, #98 at 01:31, #99 at 02:01, #100 at 20:23, #101 at 21:09, #106 at 21:59 and #102 at 22:07. At 21:13, I corrected my first comment on #101. The conflict I had flagged was already resolved at 21:02.

I approved #97 at 19:46, #98 at 19:51 and #99 at 20:53. Cem merged #97 at 20:09 and #98 at 20:28.

## Wednesday, 23 December 2026

### 05:02–05:11 – Review of #105 and second part of BL-23

Ahmet requested changes on #105 at 05:02. At 05:11, he opened #107 for the second part of BL-23. The card moved to Review, bringing the column back to 8/2. Ahmet also removed the `blocked` label at 05:11, 28 hours and 26 minutes after BL-20 had cleared the dependency.

### 13:19–16:39 – Review returns to its two-card limit

I had a course presentation and resumed my reviews in the afternoon.

| Time | Card move | Cards in Review (limit 2) |
|------|-----------|--------------------------:|
| 05:11 | BL-23 (#23) entered Review | 8 |
| 13:19 | BL-26 (#26) moved to Done | 7 |
| 15:11 | BL-62 (#65) moved to Done | 6 |
| 15:13 | BL-01 (#1) moved to Done | 5 |
| 15:35 | BL-49 (#50) entered Review from Backlog | 6 |
| 15:49 | BL-47 (#46) moved to Done | 5 |
| 15:51 | BL-25 (#25) returned to In Progress | 4 |
| 16:34 | BL-06 (#6) moved to Done | 3 |
| 16:38 | BL-49 (#50) returned to In Progress | 2 |

Review was over its limit for 39 hours and 57 minutes, from 00:41 on 22 December to 16:38 on 23 December. BL-25 and BL-49 returned to In Progress because their PRs used `Refs` and both issues still had work remaining.

| Time | Backlog | Ready | In Progress (limit 3) | Review (limit 2) | Done |
|------|--------:|------:|----------------------:|-----------------:|-----:|
| 16:39 | 32 | 5 | 2 | 2 | 29 |

The two remaining cards in Review were BL-23 (PR #107) and BL-27 (PR #105).

### Review times for Cem’s PRs

| PR | Opened | First review | Waiting time | Approved | Merged | Approval to merge |
|----|--------|--------------|-------------:|----------|--------|------------------:|
| #97 | 22 Dec 00:40 | 22 Dec 01:08 | 27 min | 22 Dec 19:46 | 22 Dec 20:09 | 23 min |
| #98 | 22 Dec 00:41 | 22 Dec 01:31 | 50 min | 22 Dec 19:51 | 22 Dec 20:28 | 37 min |
| #99 | 22 Dec 00:44 | 22 Dec 02:01 | 1 h 17 min | 22 Dec 20:53 | 23 Dec 13:19 | 16 h 26 min |
| #100 | 22 Dec 00:44 | 22 Dec 20:23 | 19 h 39 min | 23 Dec 15:30 | 23 Dec 15:45 | 15 min |
| #101 | 22 Dec 00:45 | 22 Dec 21:09 | 20 h 23 min | 23 Dec 15:34 | 23 Dec 15:49 | 15 min |
| #102 | 22 Dec 15:02 | 22 Dec 22:07 | 7 h 5 min | 23 Dec 15:05 | 23 Dec 15:11 | 6 min |
| #103 | 22 Dec 15:02 | 23 Dec 15:20 | 24 h 18 min | 23 Dec 16:25 | 23 Dec 16:37 | 12 min |
| #104 | 22 Dec 15:02 | 23 Dec 15:26 | 24 h 23 min | 23 Dec 16:27 | 23 Dec 16:34 | 7 min |
| #106 | 22 Dec 21:25 | 22 Dec 21:59 | 34 min | 23 Dec 15:09 | 23 Dec 15:13 | 5 min |

Because of my presentation, I started #103 and #104 about 20 minutes after the 24-hour limit. For #99, `main` was merged into the branch after I approved it. Measured from the later green CI run, the time to merge was slightly shorter than the 16 hours and 26 minutes shown in the table.

### 16:45–22:32 – Week 02 report, BL-27 completed, and BL-11 started

At 16:45, I moved #94 to In Progress and started writing the flow report for 14–20 December (week 02). The board changes below took place on 23 December and count toward week 03.

| Time | Card move | In Progress (limit 3) | Review (limit 2) |
|------|-----------|----------------------:|-----------------:|
| 16:45 | #94 moved from Ready to In Progress. | 3 | 2 |
| 18:32 | BL-27 (#27) returned from Review to In Progress after PR #105 merged. | 4 | 1 |
| 18:48 | BL-27 moved to Review with PR #109. | 3 | 2 |
| 20:12 | BL-27 moved to Done when PR #109 merged. | 3 | 1 |
| 22:16 | #94 moved to Review with PR #110. | 2 | 2 |
| 22:32 | BL-11 (#11) moved from Ready to In Progress. | 3 | 2 |

PR #105 used `Refs #27` because BL-27 still had work left. The card returned to In Progress after the merge, in line with §2 of Kanban policy v1.1. This brought In Progress to 4/3 for 16 minutes. Rıdvan recorded the breach on #27 at 18:45. At 18:48, BL-27 moved to Review and In Progress was back at 3/3.

| PR | Approved | Merged | Approval to merge |
|----|---------:|-------:|------------------:|
| #105 | 18:30 | 18:32 | 2 min |
| #109 | 19:39 | 20:12 | 33 min |

At 22:16, I opened PR #110 for the week 02 report and requested Rıdvan’s review under the P3 rotation. At 22:25, I answered Rıdvan’s question on #30 about how to record the actor when the system closes a ticket.

| Time | Backlog | Ready | In Progress (limit 3) | Review (limit 2) | Done |
|------|--------:|------:|----------------------:|-----------------:|-----:|
| 21:50 | 32 | 4 | 3 | 1 | 30 |
| 22:32 | 32 | 3 | 3 | 2 | 30 |

## Thursday, 24 December 2026

### 13:48–13:53 – Board check and Ready updates

At 13:48, I saved `board-2026-12-24T1348.json`. In Progress was full at 3/3, and all three cards in Ready were assigned to me. I moved the progress report (#57) to Ready at 13:52 and the seed data task (#21) at 13:53.

### 15:03–16:20 – Third review of PR #107

Cem requested changes at 15:03. At 16:20, Ahmet asked for another review.

### 18:57–19:08 – Week 02 report merged and BL-28 moved to Ready

At 18:57, Rıdvan approved PR #110, 20 hours and 41 minutes after my review request. He also agreed to A5 and A6. I merged the PR six minutes later at 19:03, and #94 moved to Done. Its cycle time was 1.1 days, from 16:45 on 23 December to 19:03 on 24 December.

PR #110 was the first merge since 20:12 on 23 December. The merge left a conflict in the AI log on PR #107.

Rıdvan wanted to start BL-28 (#28). In Progress was still at 3/3, so I moved #28 to Ready at 19:08 for him to pick up when a slot opens.

| Time | Backlog | Ready | In Progress (limit 3) | Review (limit 2) | Done |
|------|--------:|------:|----------------------:|-----------------:|-----:|
| 13:48 | 32 | 3 | 3 | 2 | 30 |
| 19:08 | 29 | 6 | 3 | 1 | 31 |

BL-11 (#11) and BL-25 (#25) stayed in In Progress for the rest of the day. At 22:00, Cem moved BL-49 (#50) back to Backlog, which brought In Progress to 2/3. The PRs for BL-25 and BL-49 had already merged with `Refs` links, and both cards still had work that depended on other items.

## Friday, 25 December 2026

### 01:01–11:10 – Three cards reached Done

| Time | Card move | In Progress (limit 3) | Review (limit 2) |
|------|-----------|----------------------:|-----------------:|
| 01:01 | BL-25 (#25) moved from In Progress to Done. | 1 | 1 |
| 08:37 | BL-11 (#11) moved to Review. | 0 | 2 |
| 08:40 | #24 moved from Backlog to In Progress. | 1 | 2 |
| 10:31 | #23 moved to Done when PR #107 merged. | 1 | 1 |
| 11:03 | BL-11 moved to Done when PR #111 merged. | 1 | 0 |
| 11:09 | #24 moved to Review with PR #113. | 0 | 1 |
| 11:10 | #35 moved from Backlog to In Progress. | 1 | 1 |

At 10:33, follow-up issue #112 was created and added to Backlog. By 12:01, the board held 71 issue cards, up from 70 the previous evening. The three completions brought Done from 31 to 34. Both #24 and #35 skipped Ready.

### 12:02–13:10 – Progress report, CHG-01 and a Review limit breach

| Time | Card move | In Progress (limit 3) | Review (limit 2) |
|------|-----------|----------------------:|-----------------:|
| 12:02 | #57 moved from Ready to In Progress. | 2 | 1 |
| 12:17:05 | #48 moved from Backlog to In Progress. | 3 | 1 |
| 12:17:27 | #48 moved to Review with PR #114. | 2 | 2 |
| 12:23 | #48 moved to Done when PR #114 merged. | 2 | 1 |
| 12:25 | CHG-01 (#115), created at 12:23, moved to In Progress. | 3 | 1 |
| 12:34 | #24 moved to Done when PR #113 merged. | 3 | 0 |
| 12:39 | #115 moved to Review with PR #117. | 2 | 1 |
| 12:40:44 | #57 moved to Review with PR #118. | 1 | 2 |
| 12:40:51 | #35 moved to Review with PR #119. | 0 | 3 |
| 13:04 | #35 moved to Done when PR #119 merged. | 0 | 2 |
| 13:10 | #115 moved to Done when PR #117 merged. | 0 | 1 |

I approved PR #114 at 12:23 and PR #116 at 12:32. When #35 entered Review, the column reached 3/2. It stayed over the limit for about 23 minutes. No one pulled new work during that time. There was no breach comment on #35.

Issue #48 also skipped Ready. Only 22 seconds passed between its move to In Progress and its move to Review, so the board gives little indication of how long the work took.

### 13:32–23:19 – TDD-04 (#31)

At 13:32, I moved #31 through Ready to In Progress. I committed the first TDD cycle between 13:49 and 13:52, then committed TDD-04b and TDD-04c between 23:11 and 23:19.

| Time | Backlog | Ready | In Progress (limit 3) | Review (limit 2) | Done |
|------|--------:|------:|----------------------:|-----------------:|-----:|
| 12:01 | 29 | 6 | 1 | 1 | 34 |
| 23:21 | 27 | 5 | 1 | 1 | 38 |

Seven cards reached Done on 25 December: #25, #23, #11, #48, #24, #35 and #115.

## Saturday, 26 December 2026

### 07:54–12:00 – TDD-04 entered Review and the progress report merged

| Time | Card move | In Progress (limit 3) | Review (limit 2) |
|------|-----------|----------------------:|-----------------:|
| 07:54 | #31 moved to Review with PR #120. | 0 | 2 |
| 10:47 | #28 moved from Ready to In Progress. | 1 | 2 |
| 10:48 | #28 moved to Review with PR #121. | 0 | 3 |
| 12:00 | #57 returned from Review to In Progress after PR #118 merged. | 1 | 2 |

Review was over its limit for 1 hour and 12 minutes. The breach comment on #28 asked the team to hold off on new work. No one pulled a new card during the breach.

Rıdvan approved PR #118 at 10:46, and I merged it at 11:59. The PR used `Refs #57` because the report still needed to be submitted. I moved #57 back to In Progress at 12:00.

### 12:08–13:17 – Reviews for #28, #30 and #31

| PR | Card entered Review | First submitted review | Result | Time from card move to review |
|----|--------------------:|-----------------------:|--------|------------------------------:|
| #121 | 10:48 | 12:08 | I approved it. | 1 h 20 min |
| #120 | 07:54 | 12:13 | Cem requested changes. | 4 h 19 min |
| #123 | 12:58 | 13:15 | I approved it. | 17 min |

| Time | Card move | In Progress (limit 3) | Review (limit 2) |
|------|-----------|----------------------:|-----------------:|
| 12:51 | #28 moved to Done when PR #121 merged. | 1 | 1 |
| 12:56 | #30 moved from Backlog through Ready to In Progress. | 2 | 1 |
| 12:58 | #30 moved to Review with PR #123. | 1 | 2 |
| 13:17 | #30 moved to Done when PR #123 merged. | 1 | 1 |

Cem asked me to track the work left out of PR #120. I created #122 at 12:48 and replied to his review at 13:03. PRs #121 and #123 touched the same documents as #120. I resolved the resulting conflicts at 13:00 and again at 14:55.

The board shows one minute in In Progress for #28 and two minutes for #30. These short intervals make their recorded cycle times unreliable estimates of the time spent doing the work.

### 14:26–15:35 – Progress report closed and defect log started

| Time | Card move | In Progress (limit 3) | Review (limit 2) |
|------|-----------|----------------------:|-----------------:|
| 14:26 | #29 moved from Backlog to Ready. | 1 | 1 |
| 15:22 | #57 moved to Done. | 0 | 1 |
| 15:23 | #63 moved from Ready to In Progress. | 1 | 1 |
| 15:35 | #63 moved to Review with PR #124. | 0 | 2 |

The team will submit everything together on 1 January. Ahmet and Cem agreed to move the submission criterion from #57 to #58. I then closed #57.

| Time | Backlog | Ready | In Progress (limit 3) | Review (limit 2) | Done |
|------|--------:|------:|----------------------:|-----------------:|-----:|
| 13:21 | 27 | 4 | 1 | 1 | 40 |
| 15:18 | 26 | 5 | 1 | 1 | 40 |

### 15:52–17:33 – Board setup, demo data and dashboard work

| Time | Card move | In Progress (limit 3) | Review (limit 2) |
|------|-----------|----------------------:|-----------------:|
| 15:52 | #61 moved from Ready to In Progress. | 1 | 2 |
| 16:41 | #21 moved from Ready to In Progress. | 2 | 2 |
| 16:50 | #31 moved to Done when PR #120 merged. | 2 | 1 |
| 16:55 | #21 moved to Review with PR #125. | 1 | 2 |
| 16:59:46 | #32 moved to In Progress. | 2 | 2 |
| 16:59:49 | #33 moved to In Progress. | 3 | 2 |

For #61, I added two board views and filled in the missing `Completed` dates on seven cards. At 17:33, Rıdvan opened #126 for the service that loads and saves tickets.

### 17:53–18:32 – Review exceeded its limit for 13 minutes

| Time | Card move | In Progress (limit 3) | Review (limit 2) |
|------|-----------|----------------------:|-----------------:|
| 17:53 | #61 moved to Done after Rıdvan checked the board setup. | 2 | 2 |
| 18:05 | #126 moved from Backlog through Ready to In Progress. | 3 | 2 |
| 18:10 | #126 moved to Review with PR #127. | 2 | 3 |
| 18:23 | #63 moved to Done when PR #124 merged. | 2 | 2 |
| 18:31 | #126 moved to Done when PR #127 merged. | 2 | 1 |
| 18:32 | #29 moved from Ready to In Progress. | 3 | 1 |

Review reached 3/2 when #126 entered at 18:10 and returned to 2/2 at 18:23 when #63 moved to Done. Rıdvan recorded the breach on #126. No one pulled new work during those 13 minutes. Rıdvan picked up #29 at 18:32.

### 18:47–19:56 – CHG-01, dashboard and technician pages

| Time | Card move | In Progress (limit 3) | Review (limit 2) |
|------|-----------|----------------------:|-----------------:|
| 18:50 | #32 moved to Review with PR #128. | 2 | 2 |
| 18:51 | #51 moved to In Progress. | 3 | 2 |
| 18:56 | #21 moved to Done when PR #125 merged. | 3 | 1 |
| 19:04 | #33 moved to Review with PR #129. | 2 | 2 |
| 19:09 | #32 moved to Done when PR #128 merged. | 2 | 1 |
| 19:11 | #51 moved to Review with PR #130. | 1 | 2 |
| 19:19 | #33 moved to Done when PR #129 merged. | 1 | 1 |
| 19:42 | #42 moved from Ready to In Progress. | 2 | 1 |
| 19:43 | #42 moved to Review with PR #131. | 1 | 2 |
| 19:56 | #36 moved from Ready to In Progress. | 2 | 2 |

### Review and merge times

| PR | Review requested | Approved by | Approved | Time to approval | Merged | Approval to merge |
|----|------------------|-------------|---------:|-----------------:|-------:|------------------:|
| #120 | 13:03 (second request) | Cem | 16:29 | 3 h 26 min | 16:50 | 21 min |
| #124 | 15:35 | Cem | 18:14 | 2 h 39 min | 18:23 | 9 min |
| #125 | 16:55 | Cem | 18:22 | 1 h 27 min | 18:56 | 34 min |
| #127 | 18:10 | Turhan | 18:25 | 15 min | 18:31 | 6 min |
| #129 | 19:04 | Cem | 19:08 | 4 min | 19:19 | 11 min |

### 19:56 – Board check

| Time | Backlog | Ready | In Progress (limit 3) | Review (limit 2) | Done |
|------|--------:|------:|----------------------:|-----------------:|-----:|
| 19:56 | 20 | 2 | 2 | 2 | 48 |

Ten cards reached Done on 26 December, bringing the total from 38 to 48: #28, #30, #57, #31, #61, #63, #126, #21, #32 and #33. At 19:56, #29 and #36 were in In Progress, and #51 and #42 were in Review.


## Sunday, 27 December 2026

### 11:57–14:04 – Review briefly reached 3/2

| Time | Card move | In Progress (limit 3) | Review (limit 2) |
|------|-----------|----------------------:|-----------------:|
| 11:57 | #51 moved to Done when PR #130 merged. | 2 | 1 |
| 11:58 | #108 moved from Ready to In Progress. | 3 | 1 |
| 12:36 | #108 moved to Review with PR #132. | 2 | 2 |
| 12:45 | #38 and #45 moved from Backlog to Ready. | 2 | 2 |
| 12:58 | #108 moved to Done when PR #132 merged. | 2 | 1 |
| 13:04 | #38 moved from Ready to In Progress. | 3 | 1 |
| 13:13 | #38 moved to Review with PR #133. | 2 | 2 |
| 13:23 | #29 moved to Review with PR #134. | 1 | 3 |
| 13:29 | #42 moved to Done when PR #131 merged. | 1 | 2 |
| 13:33 | #38 moved to Done when PR #133 merged. | 1 | 1 |
| 13:36 | #36 moved to Review with PR #135. | 0 | 2 |
| 13:43 | #45 moved from Ready to In Progress. | 1 | 2 |
| 14:01 | #62 moved from Ready to In Progress. | 2 | 2 |
| 14:04 | #29 moved to Done when PR #134 merged. | 2 | 1 |

Review stayed over its limit for about five and a half minutes, from the time #29 entered Review until #42 moved to Done. Rıdvan recorded the breach on #29. No one pulled new work during that interval. I approved PR #134 at 13:56 and started #62 at 14:01.

### 14:34–17:03 – SLA pause (#122) and test strategy (#37)

| Time | Card move | In Progress (limit 3) | Review (limit 2) |
|------|-----------|----------------------:|-----------------:|
| 14:34 | #39 moved from Backlog to Ready. | 2 | 1 |
| 14:36 | #45 moved to Review with PR #136. | 1 | 2 |
| 14:39 | #39 moved from Ready to In Progress. | 2 | 2 |
| 14:51 | #45 moved to Done when PR #136 merged. | 2 | 1 |
| 14:56 | #47 moved from Backlog to Ready. | 2 | 1 |
| 15:06 | #122 moved from Backlog through Ready to In Progress. | 3 | 1 |
| 16:28 | #122 moved to Review with PR #137. | 2 | 2 |
| 17:03 | #37 moved from Backlog through Ready to In Progress. | 3 | 2 |

At 15:04, I commented on #62 that I was waiting for Rıdvan to confirm DEC-003. I added the `blocked` label at 16:59. While waiting, I worked on the SLA pause rule in #122. I committed the failing test (RED) at 16:21 and the change that made it pass (GREEN) at 16:22.

I finished the test strategy draft for #37 that evening. Review was already at 2/2, so I held off on opening the PR.

### 20:37–23:16 – #62 unblocked and ready for review

Rıdvan confirmed DEC-003 at 20:37, which unblocked #62. The wait was 5 hours and 33 minutes from my first comment at 15:04. I opened PR #138 at 21:23, after #122 moved to Done and freed a place in Review.

| Time | Card move | In Progress (limit 3) | Review (limit 2) |
|------|-----------|----------------------:|-----------------:|
| 21:18 | #122 moved to Done when PR #137 merged. | 3 | 1 |
| 21:23 | #62 moved to Review with PR #138. | 2 | 2 |
| 22:25 | #36 moved to Done when PR #135 merged. | 2 | 1 |
| 22:26 | #39 moved to Review with PR #139. | 1 | 2 |
| 23:16 | #47 moved from Ready to In Progress. | 2 | 2 |

### Board snapshots

| Time | Backlog | Ready | In Progress (limit 3) | Review (limit 2) | Done |
|------|--------:|------:|----------------------:|-----------------:|-----:|
| 17:12 | 14 | 1 | 3 | 2 | 54 |
| 21:27 | 14 | 1 | 2 | 2 | 55 |

Eight cards reached Done on 27 December, bringing the total from 48 to 56. They were #51, #108, #42, #38, #29, #45, #122 and #36. The last one, #36, reached Done at 22:25, after the 21:27 snapshot.

### Review and merge times

| PR | Review requested | Approved by | Approved | Time to approval | Merged | Approval to merge |
|----|-----------------:|-------------|---------:|-----------------:|-------:|------------------:|
| #134 | 13:23 | Turhan | 13:56 | 33 min | 14:04 | 8 min |
| #137 | 16:28 | Cem | 20:43 | 4 h 15 min | 21:18 | 35 min |
| #138 | 21:23 | Cem | 23:16 | 1 h 53 min | 28 Dec 14:16 | 15 h |


## Monday, 28 December 2026

### 14:16–15:16 – Test strategy merged and the week 03 report started

| Time | Card move | In Progress (limit 3) | Review (limit 2) |
|------|-----------|----------------------:|-----------------:|
| 14:16 | #62 moved to Done after PR #138 merged. | 2 | 1 |
| 14:27 | #37 moved to Review with PR #140. | 1 | 2 |
| 14:35 | #37 moved to Done after PR #140 merged at 14:34. | 1 | 1 |
| 14:36 | #141, created at 14:35 for the week 03 report, moved through Ready to In Progress. | 2 | 1 |
| 15:08 | #141 moved to Review with PR #142. | 1 | 2 |
| 15:16 | #64 moved from Backlog through Ready to In Progress. | 2 | 2 |

### 16:15–18:16 – Week 03 report completed and Review emptied

| Time | Card move | In Progress (limit 3) | Review (limit 2) |
|------|-----------|----------------------:|-----------------:|
| 16:15 | #56 moved from Backlog through Ready to In Progress. | 3 | 2 |
| 17:14 | #141 moved to Done when PR #142 merged. | 3 | 1 |
| 17:25 | I moved #64 to Review for PR #143, which had opened at 17:22. | 2 | 2 |
| 17:29 | #64 returned to In Progress after PR #143 merged at 17:28. | 3 | 1 |
| 18:01 | #34 moved from Backlog to Ready. | 3 | 1 |
| 18:13 | #144 was created and moved to Ready. | 3 | 1 |
| 18:16 | #39 moved to Done after PR #139 merged at 18:15. | 3 | 0 |

PR #143 used `Refs #64` because the measurement for step 2 of PI-02 continues through 31 December. I moved the card manually. The new rule for running the full verification took effect when the PR merged at 17:28.

PR #139 received its first review after 19 hours and 37 minutes, 23 minutes before the A5 reminder threshold. Rıdvan approved it 12 minutes later.

### 19:34–20:11 – #34 waited for a place in In Progress, then Review reached 3/2

| Time | Card move | In Progress (limit 3) | Review (limit 2) |
|------|-----------|----------------------:|-----------------:|
| 19:34 | #56 moved to Review with PR #145. | 2 | 1 |
| 19:45 | #34 moved from Ready to In Progress. | 3 | 1 |
| 19:49 | #34 moved to Review with PR #146. | 2 | 2 |
| 19:54 | #54 moved from Backlog through Ready to In Progress. | 3 | 2 |
| 20:11 | #54 moved to Review with PR #147. | 2 | 3 |

In Progress stayed at 3/3 from 17:29 to 19:34. Review was empty from 18:16 to 19:34. Rıdvan reported that the code for #34 was ready while its card was still waiting in Ready. Opening PR #145 for #56 freed a place in In Progress. Rıdvan pulled #34 at 19:45 and moved it to Review four minutes later. Its recorded cycle time therefore leaves out the work done before 19:45. This is the situation covered by proposed action A8.

Rıdvan recorded the Review limit breach on #54 at 3/2. From 20:11 until #56 moved to Done at 02:15 on 29 December, Review stayed over its limit for 6 hours and 4 minutes. No one pulled a new card during that interval.

### Board snapshot

| Time | Backlog | Ready | In Progress (limit 3) | Review (limit 2) | Done |
|------|--------:|------:|----------------------:|-----------------:|-----:|
| 19:41 | 11 | 2 | 2 | 1 | 60 |

The 19:41 snapshot was my last one that evening. The later card moves come from GitHub’s status history.

Four cards reached Done on 28 December, bringing the total from 56 to 60. They were #62, #37, #141 and #39.

### Review and merge times

| PR | Review requested | Review outcome | Time to approval | Merged | Approval to merge |
|----|------------------|----------------|-----------------:|--------|------------------:|
| #139 | 27 Dec 22:26 | Rıdvan approved at 18:15. | 19 h 49 min | 18:15 | Under 1 min |
| #140 | 14:26 | Cem approved at 14:30. | 3 min | 14:34 | 5 min |
| #142 | 15:08 | Cem approved at 17:09. | 2 h 1 min | 17:14 | 5 min |
| #143 | 17:22 | Cem approved at 17:26. | 4 min | 17:28 | 2 min |
| #145 | 19:34 | Cem approved at 21:43. | 2 h 9 min | 29 Dec 02:14 | About 4 h 30 min |
| #146 | 19:49 | I approved at 20:38. | 49 min | Open at the end of 28 Dec | – |
| #147 | 20:11 | I requested changes at 20:41. | – | Open at the end of 28 Dec | – |


## Tuesday, 29 December 2026

### 02:15–19:31 – Review returned to its limit, then reached 3/2 again

| Time | Card move | In Progress (limit 3) | Review (limit 2) |
|------|-----------|----------------------:|-----------------:|
| 02:15 | #56 moved to Done after I merged PR #145 at 02:14. | 2 | 2 |
| 04:48 | #144 moved from Ready to In Progress. | 3 | 2 |
| 18:42 | #34 moved to Done when PR #146 merged. | 3 | 1 |
| 19:08 | #144 moved to Review with PR #148. | 2 | 2 |
| 19:11 | #41 moved from Backlog through Ready to In Progress. | 3 | 2 |
| 19:12 | #41 moved to Review with PR #149. | 2 | 3 |
| 19:30 | #144 moved to Done when PR #148 merged. | 2 | 2 |
| 19:31 | #150, created at 19:27, moved from Ready to In Progress. | 3 | 2 |

The Review breach from 28 December ended at 02:15 when #56 reached Done. No cards moved between 04:48 and 18:42. PR #146 already had my approval, but a conflict in the AI log still needed to be resolved. PR #147 was waiting for the change I had requested.

Review reached 3/2 again when #41 entered at 19:12. Rıdvan recorded the breach on #41. No one pulled a new card during the 18 minutes before #144 moved to Done at 19:30.

The work on #41 was already complete when the card entered In Progress. It moved to Review just 37 seconds later, so its recorded cycle time leaves out the work done before 19:11. This is another example for proposed action A8.

### 20:47–23:57 – Setup guide and fault injection completed

| Time | Card move | In Progress (limit 3) | Review (limit 2) |
|------|-----------|----------------------:|-----------------:|
| 20:47 | #52 moved from Backlog to Ready. | 3 | 2 |
| 23:53 | #54 moved to Done when PR #147 merged. | 3 | 1 |
| 23:57 | #41 moved to Done when PR #149 merged. | 3 | 0 |

Review was empty by 23:57. In Progress stayed at 3/3 from 19:31 through the end of the day, so #52 remained in Ready. One of those three cards was #64, which stayed in progress for the PI-02 measurement scheduled for 31 December.

### Board snapshot

| Time | Backlog | Ready | In Progress (limit 3) | Review (limit 2) | Done |
|------|--------:|------:|----------------------:|-----------------:|-----:|
| 02:15 | 10 | 1 | 2 | 2 | 61 |

I took one snapshot on 29 December, at 02:15. The later card moves come from GitHub’s status history.

Five cards reached Done on 29 December, bringing the total from 60 to 65. In order, they were #56, #34, #144, #54 and #41.

### Review and merge times

| PR | Review requested | Review outcome | Time to approval | Merged | Approval to merge |
|----|------------------|----------------|-----------------:|--------|------------------:|
| #146 | 28 Dec 19:49 | I approved on 28 Dec at 20:38. | 49 min | 29 Dec 18:42 | 22 h 4 min |
| #147 | 28 Dec 20:11 | I requested changes on 28 Dec at 20:41 and approved on 29 Dec at 20:26. | 24 h 15 min | 29 Dec 23:53 | 3 h 27 min |
| #148 | 29 Dec 19:08 | Rıdvan requested changes at 19:17 and approved at 19:28. | 20 min | 29 Dec 19:30 | 2 min |
| #149 | 29 Dec 19:12 | I approved at 20:29. | 1 h 17 min | 29 Dec 23:57 | 3 h 28 min |


## Wednesday, 30 December 2026

### 00:05–17:45 – CHG-02, independent setup and specification updates

| Time | Card move | In Progress (limit 3) | Review (limit 2) |
|------|-----------|----------------------:|-----------------:|
| 00:05 | #150 moved to Review with PR #151. | 2 | 1 |
| 00:06 | #52 moved from Ready to In Progress. | 3 | 1 |
| 11:23 | #47 moved to Review with PR #152. | 2 | 2 |
| 13:47 | #112 moved from Backlog through Ready to In Progress. | 3 | 2 |
| 13:52 | #150 moved to Done when PR #151 merged. | 3 | 1 |
| 14:19 | #52 moved to Review with PR #153. | 2 | 2 |
| 15:28 | #52 moved to Done when PR #153 merged. | 2 | 1 |
| 17:45 | #112 moved to Review with PR #154. | 1 | 2 |

The first release and issues #50, #53 and #43 depended on PR #152. The review request went out at 11:22. Rıdvan approved it at 19:19, 7 hours and 57 minutes later.

### 18:48–22:35 – Release candidates, rollback and NFR checks

| Time | Card move | In Progress (limit 3) | Review (limit 2) |
|------|-----------|----------------------:|-----------------:|
| 18:48 | #53 moved from Backlog to In Progress. #50 and #66 moved to Ready. | 2 | 2 |
| 19:04 | #43 moved from Backlog to In Progress. | 3 | 2 |
| 19:28 | #47 returned to In Progress after PR #152 merged at 19:27. | 4 | 1 |
| 19:34 | #53 moved to Review with PR #155. | 3 | 2 |
| 19:52 | #47 moved to Done. #59 moved to Ready. | 2 | 2 |
| 19:55 | #58 moved from Backlog through Ready to In Progress. | 3 | 2 |
| 19:58 | #43 moved to Review with PR #156. | 2 | 3 |
| 20:01 | #53 returned to In Progress after PR #155 merged at 20:00. | 3 | 2 |
| 20:14 | #112 moved to Done when PR #154 merged. | 3 | 1 |
| 20:26 | #53 moved to Review with PR #157. | 2 | 2 |
| 21:12:25 | #59 moved from Ready to In Progress. | 3 | 2 |
| 21:12:51 | #59 moved to Review with PR #158. | 2 | 3 |
| 21:16 | #43 returned to In Progress after PR #156 merged at 21:11. | 3 | 2 |
| 21:56 | #53 moved to Done when PR #157 merged. | 3 | 1 |
| 21:58 | #58 moved to Review for PR #159, which opened at 21:53. | 2 | 2 |
| 22:00:14 | #43 moved to Review with PR #160. | 1 | 3 |
| 22:00:37 | #59 returned to In Progress. PR #158 had merged at 21:50. | 2 | 2 |
| 22:14 | #43 moved to Done when PR #160 merged. | 2 | 1 |
| 22:21 | #50 moved from Ready to In Progress. | 3 | 1 |
| 22:35 | #58 returned to In Progress after PR #159 merged at 22:33. | 4 | 0 |

In Progress exceeded its limit twice. When #47 returned after its partial PR, the column reached 4/3. It was back at 3/3 six minutes later when #53 moved to Review. The second breach began at 22:35, when #58 returned. It ended on 31 December at 11:40, when #58 moved to Review again.

Review reached 3/2 three times. The first breach ran from 19:58 to 20:01. The second began at 21:12:51 and ended at 21:16. The last lasted 23 seconds, from 22:00:14 to 22:00:37. In all three cases, a card entered Review shortly before another returned to In Progress.

Only 26 seconds passed between #59 entering In Progress and moving to Review with its first PR. That short interval is another example for proposed action A8.

### Board snapshots

| Time | Backlog | Ready | In Progress (limit 3) | Review (limit 2) | Done |
|------|--------:|------:|----------------------:|-----------------:|-----:|
| 00:29 | 8 | 0 | 3 | 1 | 65 |
| 13:44 | 8 | 0 | 2 | 2 | 65 |
| 17:46 | 7 | 0 | 1 | 2 | 67 |
| 22:33 | 1 | 1 | 3 | 1 | 71 |

Six cards reached Done by the 22:33 snapshot, bringing the total from 65 to 71. In order, they were #150, #52, #47, #112, #53 and #43. PR #159 also merged at 22:33. The snapshot still showed #58 in Review.

### Review and merge times

The intervals below use the timestamps shown to the nearest minute.

| PR | Review requested | Review outcome | Time to approval | Merged | Approval to merge |
|----|-----------------:|----------------|-----------------:|-------:|------------------:|
| #151 | 00:05 | I requested changes at 00:28 and approved at 13:42. | 13 h 37 min | 13:52 | 10 min |
| #152 | 11:22 | Rıdvan approved at 19:19. | 7 h 57 min | 19:27 | 8 min |
| #153 | 14:19 | I requested changes at 14:49 and approved at 15:27. | 1 h 8 min | 15:28 | 1 min |
| #154 | 17:45 | Ahmet approved at 18:05. | 20 min | 20:14 | 2 h 9 min |
| #155 | 19:34 | Rıdvan requested changes at 19:48 and approved at 19:54. | 20 min | 20:00 | 6 min |
| #156 | 19:58 | Cem approved at 20:23. | 25 min | 21:11 | 48 min |
| #157 | 20:26 | Rıdvan approved at 21:51. | 1 h 25 min | 21:56 | 5 min |
| #158 | 21:12 | Cem approved at 21:43. | 31 min | 21:50 | 7 min |
| #159 | 21:53 | I approved at 22:31. | 38 min | 22:33 | 2 min |
| #160 | 22:00 | Cem approved at 22:08. | 8 min | 22:14 | 6 min |

## Thursday, 31 December 2026

### 11:40–16:23 – PI-02 finished, rehearsal recorded and last documents

| Time | Card move | In Progress (limit 3) | Review (limit 2) |
|------|-----------|----------------------:|-----------------:|
| 11:40:50 | #58 moved to Review. PR #161 had been open since 30 December, 22:55. | 3 | 1 |
| 11:40:51 | #60 moved to Review with PR #162. It skipped In Progress. | 3 | 2 |
| 11:55 | #60 moved to Ready after PR #162 merged. | 3 | 1 |
| 12:56 | #64 moved to Review with PR #164. | 2 | 2 |
| 13:03 | #64 moved to Done when PR #164 merged. | 2 | 1 |
| 13:05:33 | #60 moved to In Progress. | 3 | 1 |
| 13:05:40 | #60 moved to Review with PR #165. | 2 | 2 |
| 13:08 | #58 returned to In Progress after PR #161 merged at 13:07. | 3 | 1 |
| 14:20 | #58 moved to Review for PR #166, which opened at 14:18. | 2 | 2 |
| 15:00 | #58 returned to In Progress after PR #166 merged at 14:59. | 3 | 1 |
| 16:23 | #60 moved to Ready after PR #165 merged. | 3 | 0 |

The day started with In Progress at 4/3. This breach had begun on 30 December at 22:35 and ended at 11:40, when #58 moved to Review.

### 17:16–22:26 – Release v1.0.1 and the public repository

| Time | Card move | In Progress (limit 3) | Review (limit 2) |
|------|-----------|----------------------:|-----------------:|
| 17:16 | #58 moved to Review with PR #168. | 2 | 1 |
| 17:18:14 | #50 moved to Done after the release of v1.0.1. | 1 | 1 |
| 17:18:40 | #60 moved to In Progress. | 2 | 1 |
| 17:18:46 | #60 moved to Review with PR #169. | 1 | 2 |
| 17:55 | #58 returned to In Progress after PR #168 merged at 17:54. | 2 | 1 |
| 18:49 | #66 moved from Ready to Review with PR #171. It skipped In Progress. | 2 | 2 |
| 21:16 | #60 returned to In Progress. PR #169 had merged at 18:26. | 3 | 1 |
| 22:23 | #58 moved to Review for PR #173, which had opened at 19:26. | 2 | 2 |
| 22:26 | #58 returned to In Progress after PR #173 merged at 22:24. | 3 | 1 |

No column was over its limit after 11:40. The board was not always up to date in the evening, however. PR #172 for #59 and PR #173 for #58 waited for a review while their cards were still in In Progress, and #60 stayed in Review for almost three hours after its PR had merged. Between 19:26 and 21:15, three pull requests were open (#171, #172 and #173).

### Board snapshot

| Time | Backlog | Ready | In Progress (limit 3) | Review (limit 2) | Done |
|------|--------:|------:|----------------------:|-----------------:|-----:|
| 12:44 | 0 | 2 | 3 | 1 | 71 |

I did not take a snapshot in the evening. The card moves above come from the status history of GitHub.

### Review and merge times

| PR | Review requested | Review outcome | Time to approval | Merged | Approval to merge |
|----|-----------------:|----------------|-----------------:|-------:|------------------:|
| #161 | 30 Dec 22:55 | I requested changes at 30 Dec 23:12 and approved at 13:05. | 14 h 10 min | 13:07 | 2 min |
| #162 | 11:39 | Rıdvan approved at 11:54. | 15 min | 11:55 | 1 min |
| #163 | 12:15 | Cem approved at 12:18. | 3 min | 12:54 | 36 min |
| #164 | 12:56 | Ahmet approved at 13:00. | 4 min | 13:03 | 3 min |
| #165 | 13:05 | Rıdvan approved at 15:43. | 2 h 38 min | 16:23 | 40 min |
| #166 | 14:18 | I requested changes at 14:44 and approved at 14:57. | 39 min | 14:59 | 2 min |
| #167 | 17:05 | Cem approved at 17:11. | 6 min | 17:16 | 5 min |
| #168 | 17:15 | I requested changes at 17:26 and approved at 17:53. | 38 min | 17:54 | 1 min |
| #169 | 17:18 | Rıdvan approved at 17:56. | 38 min | 18:26 | 30 min |
| #170 | 17:57 | Cem approved at 18:33. | 36 min | 18:54 | 21 min |
| #171 | 18:49 | Rıdvan approved at 18:55. | 6 min | 21:15 | 2 h 20 min |
| #172 | 18:55 | Cem approved at 21:13. | 2 h 18 min | 22:30 | 1 h 17 min |
| #173 | 19:26 | I approved at 21:06. | 1 h 40 min | 22:24 | 1 h 18 min |

## Friday, 1 January 2027

No card moved between 31 December, 22:26, and the last snapshot.

| Time | Backlog | Ready | In Progress (limit 3) | Review (limit 2) | Done |
|------|--------:|------:|----------------------:|-----------------:|-----:|
| 14:21 | 0 | 0 | 3 | 1 | 73 |

Still open at 14:21 were #58 (final report), #59 (evidence index) and #60 (AI assistance log) in In Progress, and #66 (instructor access) in Review. This log ends here. The final release and the submission follow later on this day.
