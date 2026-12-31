# 15-Minute Demo Script and Defense Preparation

| | |
|---|---|
| Work item | #58 (BL-65) · course ID CC-47 |
| Target duration | **15 minutes** live demo + Q&A |
| Presenters | Member A: Ahmet Murat Akarsu · Member B: Cem Ayyıldız · Member C: Rıdvan Şevki Karslı · Member D: Turhan Gündüzoğlu |
| Companion report | [Final Project Report](final-report.md), [Quick-Start User Guide](operations/user-guide.md) |

---

## 1. Pre-Demo Checklist (5 Minutes Before Start)

1. Start Docker Desktop (`docker ps` succeeds).
2. If static demo priorities are desired during the live walkthrough, keep `compose.override.yaml` with `HELPDESK_AUTOMATION_ENABLED: "false"` (see [setup-guide.md](operations/setup-guide.md#demo-data-and-reset-bl-21-21)).
3. Run in Git Bash:
   ```bash
   docker compose up --build -d --wait
   scripts/reset-demo-data.sh
   ```
4. Open **separate browser profiles** (not regular windows of the same profile, which share the `JSESSIONID` session cookie — or use separate browsers / container tabs) pre-signed in for each demo role (`requester1`, `manager1`, `tech1`, `requester2`) to avoid losing time on `Sign out` / `Sign in` during the live walkthrough (learned from Rehearsal 1), plus reference tabs:
   - App profiles: `http://localhost:8080/` (one separate browser profile per role)
   - Tab 2: GitHub Actions latest green `main` CI run + `release.yml` run
   - Tab 3: `docs/requirements/traceability-matrix.md` and `docs/requirements/change-log.md`
   - Tab 4: `docs/process/process-improvements.md` and `docs/testing/tdd-evidence/README.md`
5. Keep one terminal open at repository root for `scripts/smoke-test.sh` and `git show tdd/TDD-05-red`.

---

## 2. Timed 15-Minute Run-of-Show

| Time | Duration | Owner | Required Demo Element | Exact Actions & Talking Points |
|---|---|---|---|---|
| `00:00–01:30` | 1.5 min | **Ahmet (A)** | Context, architecture & packaged startup | State the problem (campus IT Help Desk, 3 roles, 7 statuses, SLA rules). Briefly cite `ADR-001` (pure domain), `ADR-002` (injectable `Clock`), `ADR-003` (`@Version`). Show `docker compose ps` (`db` + `app` healthy) and `http://localhost:8080/actuator/health` (`UP`). |
| `01:30–04:30` | 3.0 min | **Ahmet (A) & Rıdvan (C)** | **1. Normal end-to-end flow (`SC-01` / `AT-01`)** | 1) Sign in as `requester1` (`helpdesk-demo-only`) → **Submit ticket** (`"Projector has no HDMI signal"`, `Classroom Equipment`, `Incident`, `"Building B, Room 204"`). Show it in **My tickets** (`Open`, `Unset`).<br>2) Sign in as `manager1` → open **Dashboard** (note `Open` & `Unassigned` counts) → open **Staff queue**, set priority `High`, assign to `tech1`.<br>3) Sign in as `tech1` → **Start work** (`In Progress`) → **Ask requester** (`Waiting for Requester`, SLA paused) → **Resume work** (`In Progress`, so the Resolve form appears per `FS-01`) → enter resolution note & **Resolve** (`Resolved`).<br>4) Sign in as `requester1` → open `/tickets/{id}`, show chronological audit history, click **Confirm and close** (`Closed`). |
| `04:30–06:00` | 1.5 min | **Rıdvan (C)** | **2. Invalid & unauthorized cases (`SC-02` / `AT-02` / `CHG-02`)** | 1) Submit blank title on `/tickets/new` → inline validation error, 0 tickets persisted (`SR-01`).<br>2) Try resolving with a spaces-only note (`"   "`, bypassing HTML `required`) → **`E-03`** rejected by server (`SR-07`).<br>3) Signed in as `requester2`, open `requester1`'s ticket URL `/tickets/{id}` → **HTTP `404` "Ticket not found"** (`CHG-02` / `NFR-03` v1.1 hides ticket existence).<br>4) Signed in as `requester1`, navigate to `/manager/dashboard` → **HTTP `403`** (`SR-16`).<br>5) On the demo ticket already reopened twice (`reopenCount = 2`), attempt 3rd reopen → **`E-05`** (`SR-11`). |
| `06:00–08:00` | 2.0 min | **Ahmet (A) & Rıdvan (C)** | **3. TDD cycle & fault injection (`TDD-01`, paired `TDD-05`, `#41`)** | Show `docs/testing/tdd-evidence/README.md` (5 cycles, every member owns ≥1). Walk through paired **`TDD-05`** (`#29`): `tdd/TDD-05-red` (`69accb5`, Ahmet RED test failing with *"nothing was thrown"*), `tdd/TDD-05-green` (`3ee9048`, Rıdvan limit logic), Ahmet's boundary tests (`1dc5b60`, catching an `OPEN` ticket defect), and `tdd/TDD-05-refactor` (`741ca06`, `ReopenRules`). Briefly show `docs/testing/fault-injection.md` (changing `>` to `>=` in `SlaRules` caught by **17/366** failing tests). |
| `08:00–09:30` | 1.5 min | **Turhan (D)** | **4. Requirement → test traceability (`traceability-matrix.md`)** | Trace **`SR-14` v1.1** end-to-end: `ELI-01` + `CHG-01` (`CF-01`) → `FS-02` / `DT-01` → `#31`, `#32`, `#144` → `ResponseDeadlineTest`, `SlaStateTest`, `TicketEscalationTest`, `TicketAutomationIntegrationTests`, and `AcceptanceScenariosIntegrationTests` (`AT-03` with controlled `Clock` checking `11:00:00` vs `11:00:01` and 2-thread `@Version` resolve conflict). |
| `09:30–11:00` | 1.5 min | **Cem (B)** | **5. CI pipeline, coverage & package/release (`ci.yml`, `release.yml`)** | Show a green GitHub Actions run (`Build and test`: Surefire unit tests + Failsafe PostgreSQL Testcontainers + JaCoCo `≥ 80%` business-logic coverage + `AssertionPresenceTests`; `Docker image build` gated on `needs: build-and-test`). Run `scripts/smoke-test.sh` in terminal (shows request ID & safe logging). Briefly show `release.yml`, `independent-setup-log.md` (`130.7 s` clean Windows clone), and rollback notes (`#53`). |
| `11:00–12:30` | 1.5 min | **Ahmet (A)** | **6. Requirement changes (`CHG-01` & `CHG-02`)** | Open `docs/requirements/change-log.md`: explain **`CHG-01`** (`SR-14` `1.0 → 1.1`, client safeguard `campusWideOutage = false`, `requirement-change-evidence.md`) and **`CHG-02`** (`NFR-03` `1.0 → 1.1`, HTTP `404` on `/tickets/{id}` to prevent ticket-ID enumeration, with honest post-merge process note). |
| `12:30–14:00` | 1.5 min | **Turhan (D)** | **7. Data-driven process improvements (`PI-01` & `PI-02`)** | Open `docs/process/process-improvements.md`: show **`PI-01`** before/after metrics (approval→merge `41 h → 16.6 h`, measurable cycle time `29% → 86%`, status history vs. sparse snapshots) and **`PI-02`** (triggered by `DEF-01` CI failure → full `./mvnw verify` rule before opening code PRs). |
| `14:00–15:00` | 1.0 min | **All** | **8. Limitations, accountability & Q&A** | Mention key limitations (`known-limitations.md`), highlight `contributions.md` and `ai-assistance-log.md` (AI used transparently, every output verified and corrected in reviews), and invite instructor questions. |

---

## 3. Defense Q&A Preparation

| Likely Question | Grounded Answer & Evidence |
|---|---|
| *Why didn't you enable GitHub branch protection or secret scanning?* | Both were unavailable on GitHub Free while the org repo was private during development (`DEC-003`, `DEC-012`) and were left unconfigured after the repo and board became public on 31 Dec 2026 (`DEC-016`, `#66`). Compensated throughout with explicit team policy (all 4 confirmed on `#62`), 0 unapproved merges verified in `week-03.md`, `.env` git-ignored, `ConfigurationHygieneTests`, and history scans. |
| *How do you prove tests aren't superficial or written after the code?* | Five `tdd/TDD-NN-red` tags with failing assertion logs before GREEN (`tdd-evidence/README.md`), `AssertionPresenceTests` static guard, `≥ 80%` JaCoCo gate on `domain`+`application`, and controlled fault injection (`#41`) where 1 boundary mutation failed 17 tests. |
| *How do you test 7-day / 3-business-day / overdue rules without sleeping?* | `ADR-002` injects `java.time.Clock` into all services and passes `Instant` into pure `domain` methods. Tests advance a `MutableClock` or `Clock.fixed` across `Europe/Istanbul` business hours and 2027 public holidays. |
| *What happens if two technicians click Resolve at the same time?* | `ADR-003` JPA `@Version` optimistic locking: `TicketService.apply` checks version and catches `OptimisticLockingFailureException`, returning `E-01` with 0 duplicate audit entries — verified with two real threads in `AT-03` (`AcceptanceScenariosIntegrationTests`). |
| *How was AI used, and how did you verify it?* | Every significant AI use is logged in `docs/process/ai-assistance-log.md` with verification steps and review corrections. Every member owns at least one TDD cycle and can explain their own code and reviews (`contributions.md`). |

---

## 4. Rehearsal Log

| Rehearsal # | Date | Participants | Measured Duration | Issues Found & Adjustments |
|---|---|---|---|---|
| 1 | 2026-12-31, started `14:00` (Europe/Istanbul) on `v1.0.0` (application code identical to `main` `5208869`, with demo data) | Ahmet Murat Akarsu, Cem Ayyıldız, Rıdvan Şevki Karslı, Turhan Gündüzoğlu | **`14 min 42 s`** (`14:41.55`, target: `≤ 15 min` — **met**) | Ahmet lost time switching accounts (`Sign out` / `Sign in`); Rıdvan, Turhan, and Cem had 0 blockers; no other issues. **Adjustment applied to §1:** keep each demo role (`requester1`, `manager1`, `tech1`, `requester2`) pre-signed in in a **separate browser profile** (regular windows of the same profile share cookies and log out the earlier session); verified with all 4 roles signed in simultaneously on 2026-12-31. |
