# Independent Setup Attempt Log

| | |
|---|---|
| Work item | #52 (BL-52) · course ID CC-39 |
| Date | 2026-12-30 |
| Tester | Ahmet Murat Akarsu (Member A — did not author `setup-guide.md` or `user-guide.md`) |
| Guide tested | [`docs/operations/setup-guide.md`](setup-guide.md) (authored by Cem Ayyıldız & Rıdvan Şevki Karslı, #54) |
| Source revision tested | `9ab2b08` (`main` on 2026-12-30) |
| Machine / OS | Microsoft Windows 11 Pro (`10.0.26300`), Git `2.56.0.windows.1`, Git Bash, Java `27`, Docker Desktop `4.103.0` (Docker Engine `29.10.2`, Docker Compose `v5.8.1`) |
| Outcome | **Passed** — clean clone built, migrated, passed smoke test, and loaded all 12 demo tickets in **2 min 11 s** (`130.7 s`) once Docker Desktop + WSL 2 were installed (~14 min prerequisite setup on a fresh Windows host) |

---

## 1. Prerequisite Setup on a Fresh Windows Machine (~14 min, 13:59–14:13)

The test machine started with Git, Git Bash, and Java installed, but **without Docker Desktop or WSL**. Installing Docker Desktop surfaced three real Windows friction points not yet covered in the Troubleshooting table:

1. **`Per-user installation` failed with missing `Virtual Machine Platform`:**
   - Error: *"Docker Desktop requires the 'Virtual Machine Platform' Windows feature, which is not enabled on this machine."*
   - Fix: re-ran the Docker Desktop installer and chose **All-users installation** (WSL 2), which enables the feature automatically.
2. **Docker Desktop failed to start with `wsl is not installed`:**
   - Error: *"Windows Subsystem for Linux (WSL) is not installed."*
   - Fix: ran `wsl --install --no-distribution` in an administrative PowerShell (fast, installs the WSL 2 engine without downloading a full Linux distro) and clicked **Restart** in Docker Desktop until the bottom-left indicator showed **Engine running**.
3. **Existing terminal did not see `docker` on `PATH`:**
   - Shells opened before installing Docker Desktop returned `'docker' is not recognized` until a new terminal was opened (or `C:\Program Files\Docker\Docker\resources\bin` was added to `PATH`).

---

## 2. Timed Clean-Clone Setup Following "Fastest way to a running application"

All steps below were executed verbatim in a fresh temporary clone directory outside the working repository (`14:13:50–14:16:01` Istanbul time), using Git Bash on Windows as instructed by `setup-guide.md`. Ahmet Murat Akarsu performed the Docker Desktop and WSL 2 installation, Windows troubleshooting, and verification interactively on his machine (§1); the timed shell commands in §2 were executed on his machine via the Antigravity assistant terminal under his supervision, with Ahmet reviewing each step and its live output.

| Step | Command | Elapsed | Exit | Observed output / verification |
|---|---|---|---|---|
| 1. Clone | `git clone https://github.com/University-Help-Desk/it-helpdesk-system.git` | `4.9 s` | `0` | Clean repository cloned at `main` (`9ab2b08`) |
| 2. Environment | `cp -n .env.example .env` (Git Bash) | `1.0 s` | `0` | Created `.env` (1,145 bytes) |
| 3. Build & start | `docker compose up --build -d --wait` | `119.4 s` | `0` | Pulled `postgres:17-alpine`, built multi-stage `helpdesk-app:dev` (JDK 21 build / JRE 21 runtime), Flyway migrated PostgreSQL 17.12 (`Started ItHelpdeskSystemApplication in 9.77 seconds`), both `helpdesk-db-1` and `helpdesk-app-1` reached `healthy` |
| 3b. Verification | `docker compose ps`, `curl http://localhost:8080/actuator/health`, `docker compose exec -T app id` | `< 1 s` | `0` | Health returned `{"groups":["liveness","readiness"],"status":"UP"}`; container ran as non-root `uid=10001(helpdesk) gid=10001(helpdesk)` |
| 4. Smoke test | `scripts/smoke-test.sh` (Git Bash) | `3.4 s` | `0` | `ok 1 health is UP`, `ok 2 signed in as requester1`, `ok 3 ticket created and shown: 155f8637-ed5c-4349-8dd3-3aae2ae747ad` (`smoke-20261230T111556Z-1..6`) |
| 5. Demo data | `scripts/reset-demo-data.sh` (Git Bash) | `2.0 s` | `0` | Loaded all 12 demo tickets (`OPEN: 2`, `ASSIGNED: 2`, `IN_PROGRESS: 2`, `WAITING_FOR_REQUESTER: 1`, `RESOLVED: 1`, `CLOSED: 3`, `CANCELLED: 1`) |
| 6. Teardown | `docker compose down -v` | `< 3 s` | `0` | Containers, network, and database volume removed cleanly; temporary clone deleted |
| **Total (Steps 1–5)** | **Clone → healthy app + smoke test + demo data** | **`130.7 s` (2 m 11 s)** | **0** | All commands from `setup-guide.md` succeeded without edits |

---

## 3. Problems Found and Resulting Guide Improvements

All findings below were fixed directly in [`docs/operations/setup-guide.md`](setup-guide.md) in the same PR:

1. **Windows Docker Desktop + WSL 2 prerequisites (from §1):**
   - Added three Windows-specific troubleshooting rows to `setup-guide.md`:
     - `Virtual Machine Platform` disabled during Docker Desktop per-user install → use **All-users installation**.
     - `wsl is not installed` on first Docker Desktop start → run `wsl --install --no-distribution` in an administrative PowerShell and restart Docker Desktop.
     - `'docker' is not recognized` immediately after install → open a new terminal so the updated `PATH` takes effect.
2. **Scheduled ticket automation effect on demo tickets & properties (follow-up from #144 / PR #148 review):**
   - Noted under **Demo data and reset** in `setup-guide.md` that with scheduled ticket automation enabled (`helpdesk.automation.enabled=true`, default interval `PT5M`), the overdue `HIGH` and `MEDIUM` demo tickets automatically escalate by one priority level within the first minutes after loading (`SR-14` v1.1 / `CHG-01`).
   - Documented `helpdesk.automation.enabled` and `helpdesk.automation.interval` in `setup-guide.md` so operators and testers know how the background sweep (`SR-08`, `SR-10`, `SR-14`) behaves and how to disable or tune it if needed.
