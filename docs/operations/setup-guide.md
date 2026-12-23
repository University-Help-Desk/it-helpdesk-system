# Setup Guide

Status: walking skeleton (BL-22, #22) with PostgreSQL and Flyway schema V1 (BL-20, #20). Docker Compose
and seed data are added by later items (#46, #21) and documented here when they exist.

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

`verify` compiles the code and runs all automated tests. Test reports are written to
`target/surefire-reports/`.

Docker must be running: every Spring test starts its own PostgreSQL 17 container (Testcontainers)
and Flyway applies the migrations in `src/main/resources/db/migration/` to it. The tests need no
database settings.

## Run

The application needs a PostgreSQL database. Start one with the same values as `.env.example`:

```bash
docker run --name helpdesk-db -e POSTGRES_USER=helpdesk -e POSTGRES_DB=helpdesk \
  -e POSTGRES_PASSWORD=change-me-local-only -p 5432:5432 -d postgres:17
cp .env.example .env               # first time only; .env is git-ignored
set -a; source .env; set +a        # export the variables into the current shell
./mvnw spring-boot:run
```

On start, Flyway migrates the empty database to the latest version (log line
`Successfully applied 1 migration ... now at version v1`). Later sessions: `docker start helpdesk-db`
before running, `docker stop helpdesk-db` afterwards.

- Home page: <http://localhost:8080/>
- Health check: <http://localhost:8080/actuator/health> returns `{"status":"UP", ...}`

To use another port: `SERVER_PORT=8081 ./mvnw spring-boot:run`.

## Sign-in and seeded users (BL-25, #25)

Every page except the home page, `/login`, static resources and the Actuator endpoints (`/actuator/**`; only `health` and `info` are exposed) requires sign-in
(form login). Users are synthetic and come from `src/main/resources/seed/users.csv` (BCrypt hashes,
no plain-text passwords). All of them share the demo password `helpdesk-demo-only`, which is only
valid for local development and tests. Login does not read the PostgreSQL `users` table yet: the
seed file stays the source for now, and a database-backed directory is a follow-up.

| User | Role | May open |
|---|---|---|
| `requester1`, `requester2` | `REQUESTER` | `/tickets` |
| `tech1`, `tech2` | `TECHNICIAN` | `/tickets`, `/staff/queue` |
| `manager1` | `MANAGER` | `/tickets`, `/staff/queue` |

A signed-in user without the needed role receives HTTP 403; an anonymous user is redirected to
`/login`. No new environment variable is needed.

## Configuration and secrets (BL-44, #49)

Every environment-specific value is read from an environment variable. The full list, with
placeholder values, is in [`.env.example`](../../.env.example):

| Variable | Used for | Local default |
|---|---|---|
| `SERVER_PORT` | HTTP port | `8080` |
| `SPRING_DATASOURCE_URL` | PostgreSQL JDBC URL (from #20) | none, set in `.env` |
| `SPRING_DATASOURCE_USERNAME` | Database user (from #20) | none, set in `.env` |
| `SPRING_DATASOURCE_PASSWORD` | Database password (from #20) | none, set in `.env` |

Local use:

```bash
cp .env.example .env               # edit values; .env is git-ignored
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
| `Port 8080 was already in use` | Stop the other process or run on another port (see above). |
| `Could not find a valid Docker environment` during `./mvnw verify` | Docker is not running. Start Docker Desktop and check with `docker ps`. |
| `Failed to configure a DataSource` or `Connection to localhost:5432 refused` on `spring-boot:run` | No database, or the variables are not exported. Start `helpdesk-db` and run `set -a; source .env; set +a` in the same shell. |
| `password authentication failed for user "helpdesk"` | The container was created with other values. Recreate it with the command in Run (`docker rm -f helpdesk-db` first; local data is lost). |
