# Setup Guide

Status: application with PostgreSQL and Flyway migrations (BL-20, #20), Docker image and Compose (BL-47, #46),
and synthetic demo data with one reset command (BL-21, #21).

How to use the application after the start, per role: [quick-start user guide](user-guide.md).

## Fastest way to a running application

Needs only Git and a running Docker with the Compose plugin (Windows: use Git Bash).

```bash
git clone https://github.com/University-Help-Desk/it-helpdesk-system.git
cd it-helpdesk-system
cp -n .env.example .env
docker compose up --build -d --wait   # returns when both services are healthy; the first build takes a few minutes
scripts/smoke-test.sh              # health, sign-in and one new ticket
scripts/reset-demo-data.sh         # optional: 12 demo tickets
```

Open <http://localhost:8080/> and sign in as `requester1` with the demo password from
[Sign-in and seeded users](#sign-in-and-seeded-users-bl-25-25). Details, stop and reset:
[Run with Docker Compose](#run-with-docker-compose-bl-47-46).

## Prerequisites

- JDK 21 (e.g. Eclipse Temurin 21). Check with `java -version`.
- Git. Maven does **not** need to be installed: the Maven Wrapper (`./mvnw`) downloads it.
- Docker (e.g. Docker Desktop), running. The tests start PostgreSQL 17 in containers and the
  application needs a PostgreSQL database. Check with `docker ps`.

## Build and test

```bash
git clone https://github.com/University-Help-Desk/it-helpdesk-system.git
cd it-helpdesk-system
./mvnw verify          # Windows: mvnw.cmd verify
```

`verify` compiles the code and runs all automated tests. Unit tests run first (reports in
`target/surefire-reports/`), then the integration tests with Failsafe (`*IntegrationTests` and `*IT0?Tests`,
reports in `target/failsafe-reports/`).

Docker must be running: every Spring test starts its own PostgreSQL 17 container (Testcontainers)
and Flyway applies the migrations in `src/main/resources/db/migration/` to it. The tests need no
database settings.

| Command | Runs | Docker |
|---|---|---|
| `./mvnw verify` | All tests and the coverage check, as in CI | needed |
| `./mvnw test` | Unit tests and a few tests that start the application | needed |
| `./mvnw test -Dtest=SlaStateTest` | One unit test class | not needed |

## Run

The application needs a PostgreSQL database. Start one with the same values as `.env.example`:

```bash
docker run --name helpdesk-db -e POSTGRES_USER=helpdesk -e POSTGRES_DB=helpdesk \
  -e POSTGRES_PASSWORD=change-me-local-only -p 5432:5432 -d postgres:17
cp -n .env.example .env               # first time only; .env is git-ignored
set -a; source .env; set +a        # export the variables into the current shell
./mvnw spring-boot:run
```

On start, Flyway migrates the empty database to the latest version (log line
`Successfully applied N migrations ... now at version vN`). Later sessions: `docker start helpdesk-db`
before running, `docker stop helpdesk-db` afterwards.

- Home page: <http://localhost:8080/>
- Health check: <http://localhost:8080/actuator/health> returns `{"status":"UP", ...}`

To use another port: `SERVER_PORT=8081 ./mvnw spring-boot:run`.

## Sign-in and seeded users (BL-25, #25)

Every page except the home page, `/login`, static resources and the Actuator endpoints (`/actuator/**`; only `health` and `info` are exposed) requires sign-in
(form login). The accounts are rows of the PostgreSQL `users` table (login name in `name`, BCrypt hash
in `password_hash`; no plain-text passwords). Flyway `V5__login_accounts.sql` creates the synthetic users
below. All of them share the demo password `helpdesk-demo-only`, which is only valid for local
development and tests. A row without a password hash cannot sign in.

| User | Role | May open |
|---|---|---|
| `requester1`, `requester2` | `REQUESTER` | `/tickets`, own tickets only |
| `tech1`, `tech2` | `TECHNICIAN` | `/tickets`, `/staff/queue`, every ticket |
| `manager1` | `MANAGER` | `/tickets`, `/staff/queue`, `/manager/dashboard`, every ticket |

A signed-in user without the needed role receives HTTP 403; an anonymous user is redirected to
`/login`. No new environment variable is needed.

## Demo data and reset (BL-21, #21)

One command deletes all data of the local database and loads the same synthetic users and tickets again:

```bash
scripts/reset-demo-data.sh
```

**All tickets, users and history entries in that database are deleted.** Use it only for the local demo database.

- Before the first use, start the database and the application once, so that Flyway creates the tables. The
  application may keep running during the reset; reload the page afterwards.
- The script finds the running Compose database or the container `helpdesk-db`. If both are running, it stops
  and asks for the name, for example `scripts/reset-demo-data.sh helpdesk-db`.
- Windows: run it in Git Bash.
- If the load fails, the old data stays, because everything runs in one transaction.

The data is in [`scripts/demo-data.sql`](../../scripts/demo-data.sql): the five sign-in users of the table above and
12 tickets with their history. Names, places and problems are invented. Times are relative to the moment of
loading, so the tickets always have the same age.

| Status | Tickets | Useful for |
|---|---|---|
| `OPEN` | 2 | One new ticket without priority; one unassigned `HIGH` ticket, 8 days old |
| `ASSIGNED` | 2 | One new `LOW` ticket; one ticket that was reopened once |
| `IN_PROGRESS` | 2 | `MEDIUM`, 9 days old, and a `CRITICAL` campus-wide outage, 7 days old: both past their deadlines |
| `WAITING_FOR_REQUESTER` | 1 | Question to the requester, open for one day |
| `RESOLVED` | 1 | Waiting for the confirmation of `requester2` |
| `CLOSED` | 3 | Closed by the requester, reopened twice (limit reached), closed by the system |
| `CANCELLED` | 1 | Cancelled by the requester with a reason |

`requester1` and `requester2` own six tickets each.

With scheduled ticket automation enabled (`helpdesk.automation.enabled=true`, default interval `PT5M`, #144),
the overdue `HIGH` and `MEDIUM` demo tickets automatically escalate by one priority level within the first
minutes after loading (`SR-14` v1.1 / `CHG-01`), and `SR-08`/`SR-10` auto-close rules run on the same interval.
To keep demo priorities static during a manual walkthrough:

- **With Docker Compose:** `.env` values are not forwarded to `app` by `compose.yaml`, so add a local
  `compose.override.yaml` (git-ignored or temporary) and restart Compose:

  ```yaml
  services:
    app:
      environment:
        HELPDESK_AUTOMATION_ENABLED: "false"
  ```

- **With `./mvnw spring-boot:run`:** pass `HELPDESK_AUTOMATION_ENABLED=false` in the environment (or
  `./mvnw spring-boot:run -Dspring-boot.run.arguments=--helpdesk.automation.enabled=false`).

`DemoDataIntegrationTests` loads the file into PostgreSQL in every CI run, so a new migration that breaks the
demo data is found there.

## Health check, smoke test and logs (BL-51, #51)

`GET /actuator/health` includes the database connection. It returns HTTP 200 with `UP`, or HTTP 503 with `DOWN`
within about 5 seconds when the database is not reachable. Only the status is shown, not the details.

The smoke test checks a running application: health, sign-in and the creation of one ticket.

```bash
scripts/smoke-test.sh                          # http://localhost:8080
scripts/smoke-test.sh http://test-host:8080    # another environment
```

It needs `bash` and `curl` (Windows: Git Bash), signs in as the seed user `requester1` (`SMOKE_USER` and
`SMOKE_PASSWORD` replace it) and creates one ticket with the title `Smoke test <UTC time>` on each run. It ends
with exit code 0, or with 1 and the request ID to search for in the log.

Every request has a request ID. It is returned in the `X-Request-Id` header and written in square brackets in
each log line of the request. A ticket creation also logs the ticket ID:

```bash
docker compose logs app | grep <request-id or ticket-id>
```

The log lines of the application contain IDs, method, path, status, duration, the name of a rejected field and
the error type. They do not contain passwords, tokens, user names, query strings or the text of a ticket.

## Run with Docker Compose (BL-47, #46)

Alternative to the `docker run` path above: Compose starts the database and the application together; no host PostgreSQL or JDK is needed. Requires Docker with the Compose plugin (`docker compose version`). JDK and Maven are not needed:
the image is built inside Docker.

```bash
cp -n .env.example .env               # placeholders only; change POSTGRES_PASSWORD for anything shared
docker compose up --build -d       # builds the image, starts PostgreSQL, then the application
docker compose ps                  # both services show "healthy" after about 30 to 60 seconds
curl http://localhost:8080/actuator/health    # {"groups":["liveness","readiness"],"status":"UP"}
```

If you already have a `.env` from an earlier version, `cp -n` keeps it unchanged: add the new `POSTGRES_*`
variables from `.env.example` to it by hand.


- `db` (PostgreSQL 17, same major version as the tests) is healthy when `pg_isready` succeeds; `app` starts only after that
  (`depends_on: condition: service_healthy`) and is healthy when `/actuator/health` returns UP.
- The database is not published on a host port; only the application is (`APP_PORT`).
- `POSTGRES_PASSWORD` has no default: `docker compose` stops with an error if it is missing.
- The image is multi-stage (JDK 21 build, JRE 21 runtime) and runs as the non-root user `helpdesk`
  (UID 10001). Check with `docker compose exec app id`.
- The application reads `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD`.
  Compose sets them for the `app` service from `POSTGRES_DB`, `POSTGRES_USER` and `POSTGRES_PASSWORD`
  with host `db`, so the values under `SPRING_DATASOURCE_*` in `.env` are only used outside Compose.
- Flyway migrates the empty database on the first start. Check it:
  `docker compose logs app | grep Flyway` and
  `docker compose exec db psql -U helpdesk -d helpdesk -c 'select version, success from flyway_schema_history'`.
- `/actuator/health` shows only `status` (details are hidden); a healthy `app` means the datasource
  connected and the migration ran, because the application stops at start if either fails.

Stop and reset:

```bash
docker compose down        # stop, keep the database volume
docker compose down -v     # stop and delete the database volume (full reset, data is lost)
```

Build the image alone: `docker build -t helpdesk:local .` (build args `VERSION` and `REVISION` set the image labels).
CI runs this build after the tests pass (job `docker-build` in `.github/workflows/ci.yml`); it does not push.

## Configuration and secrets (BL-44, #49)

Every environment-specific value is read from an environment variable. The full list, with
placeholder values, is in [`.env.example`](../../.env.example):

| Variable | Used for | Local default |
|---|---|---|
| `SERVER_PORT` | HTTP port | `8080` |
| `APP_PORT` | Host port published by Compose | `8080` |
| `POSTGRES_DB`, `POSTGRES_USER` | Database name and user of the Compose database | `helpdesk` |
| `POSTGRES_PASSWORD` | Database password of the Compose database | none, **required** |
| `APP_VERSION`, `APP_REVISION` | Image tag and labels (optional) | `dev`, `unknown` |
| `SPRING_DATASOURCE_URL` | PostgreSQL JDBC URL | none, set in `.env` |
| `SPRING_DATASOURCE_USERNAME` | Database user | none, set in `.env` |
| `SPRING_DATASOURCE_PASSWORD` | Database password | none, set in `.env` |

Application properties (in `src/main/resources/application.properties`, overridable via Spring Boot environment variables or CLI flags):

| Property | Used for | Default |
|---|---|---|
| `helpdesk.automation.enabled` | Enables scheduled auto-close (`SR-08`, `SR-10`) and overdue escalation (`SR-14` v1.1) (#144) | `true` (`false` in tests) |
| `helpdesk.automation.interval` | Fixed delay between scheduled automation runs (ISO-8601 duration) | `PT5M` |

Local use:

```bash
cp -n .env.example .env               # edit values; .env is git-ignored
set -a; source .env; set +a        # export the variables into the current shell
./mvnw spring-boot:run
```

Rules (enforced by `ConfigurationHygieneTests`):

- Every `${VARIABLE}` used in `application*.properties` must be listed in `.env.example`.
- Properties whose name contains password, secret, token, credential or api-key must be a
  `${VARIABLE}` placeholder **without** a default value.

Checks recorded on 15 Dec 2026:

| Check | Result |
|---|---|
| `.env` ignored by git | Yes. `git check-ignore -v .env` → `.gitignore:45:.env`; `.env.*` is ignored too, only `.env.example` is tracked. |
| `.env` files ever committed | None. `git log --all --name-only` lists no `.env` file. |
| Credentials in history | None. All 43 commits on all branches searched with `git log -p --all` for password, secret, token, API key, private key, AWS/GitHub/Slack key patterns and JDBC URLs with credentials. Only matches: the Maven Wrapper's `MVNW_PASSWORD` variable name and the "Account/Password" ticket category in requirement documents. |
| GitHub secret scanning / push protection | Not available. The API reports "Secret scanning is disabled on this repository"; for private organization repositories it needs a paid GitHub plan with Secret Protection, and the organization is on GitHub Free. See DEC-012. |

## Troubleshooting

| Symptom | Cause / fix |
|---|---|
| `release version 21 not supported` | The active JDK is older than 21. Point `JAVA_HOME` to JDK 21. |
| `Port 8080 was already in use` | Stop the other process or run on another port (see above). With Compose set `APP_PORT` in `.env`. |
| `Could not find a valid Docker environment` during `./mvnw verify` | Docker is not running. Start Docker Desktop and check with `docker ps`. |
| Windows Docker Desktop install fails: `Virtual Machine Platform` not enabled | Re-run the installer and choose **All-users installation** (WSL 2), which enables the Windows feature automatically. |
| Docker Desktop reports `wsl is not installed` on Windows | Run `wsl --install --no-distribution` in an administrative PowerShell, restart if prompted, then restart Docker Desktop. |
| `'docker' is not recognized` right after installing Docker Desktop on Windows | Open a new terminal (or Git Bash) so the updated `PATH` takes effect. |
| `failed to connect to the docker API at unix://...` although Docker Desktop is running | The Docker command points to another installation, for example an old Colima. Check with `docker context ls`, then run `unset DOCKER_HOST` and `docker context use desktop-linux`. |
| `Failed to configure a DataSource` or `Connection to localhost:5432 refused` on `spring-boot:run` | No database, or the variables are not exported. Start `helpdesk-db` and run `set -a; source .env; set +a` in the same shell. |
| `password authentication failed for user "helpdesk"` | The container was created with other values. Recreate it with the command in Run (`docker rm -f helpdesk-db` first; local data is lost). |
| `required variable POSTGRES_PASSWORD is missing a value` | Create `.env` from `.env.example` (`cp -n .env.example .env`). |
| `app` stays `starting` or exits | Wait up to 60 seconds for the first start, then check `docker compose logs app` (a wrong database password shows as `password authentication failed`; run `docker compose down -v` to reset the volume). |
