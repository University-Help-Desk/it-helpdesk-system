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

### Around 22:50 – Three Review items waiting on Rıdvan

| Time | Backlog | Ready | In Progress (limit 3) | Review (limit 2) | Done |
|------|--------:|------:|----------------------:|-----------------:|-----:|
| 22:50–22:59 | 43 | 14 | 2 | 3 | 4 |

The snapshot counts issue cards only. This was the first snapshot since 23:33 on 10 December. My notes identify the evening snapshot as `board-2026-12-11T22xx.json`. The exact minute and filename are unconfirmed.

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
| 13:34 | 43 | 13 | 1 | 3 | 7 |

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