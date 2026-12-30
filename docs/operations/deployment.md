# Deployment

## Release workflow (BL-48, #47)

[`release.yml`](../../.github/workflows/release.yml) runs when a `v*` tag is pushed. Each job needs the one before,
so a failure stops all later steps.

| Job | What it does |
|---|---|
| Check tag and approval | Tag is `vMAJOR.MINOR.PATCH` (or `-rc.N`) and annotated; it has an `Approved-by:` line naming someone other than the person who pushed; the commit is on `main` and has a successful CI run there; [known-limitations.md](known-limitations.md) exists |
| Build and push image | Pushes `ghcr.io/university-help-desk/it-helpdesk-system` with the tags `vX.Y.Z` and `sha-<40-character SHA>` |
| Deploy to test environment | `scripts/deploy-test.sh` starts the published image with Compose, waits for the health checks and runs the smoke test |
| Create GitHub Release | Notes from `release_notes.py`, with the link to the successful CI run and to the workflow run |

### Manual approval

The approval is the `Approved-by: <GitHub handle>` line of the annotated tag
([release-process.md](release-process.md) sections 5 and 6). The workflow checks that the line exists and names
another account than the one that pushed the tag. It cannot check that this person agreed: the evidence for that is
their comment on the release issue.

### Test environment

The test environment is a separate Compose project (`helpdesk-test`) with an empty database on the GitHub Actions
runner. It exists only during the job: there is no permanent server. The same script runs on a developer machine with
Docker: `scripts/deploy-test.sh <image>` (set `APP_PORT` if 8080 is in use).

### When a job fails

A tag is never moved or reused. After a temporary error, re-run the failed jobs. After an error in the code or the
configuration, fix it on `main` and release the next patch version. If the image was already pushed, do not use it.

## Container image and Compose (BL-47, #46)

The application is packaged by the multi-stage `Dockerfile` (JDK 21 build stage with `./mvnw`,
JRE 21 runtime stage, non-root user `helpdesk`, UID 10001, image `HEALTHCHECK` on
`/actuator/health`). `compose.yaml` starts the application and PostgreSQL, both with health checks;
the application waits for a healthy database. All configuration comes from environment variables
(`.env`, template `.env.example`). Commands, reset (`docker compose down -v`) and limits are in the
[setup guide](setup-guide.md#run-with-docker-compose-bl-47-46).

## Smoke test (BL-51, #51)

After a deployment, run `scripts/smoke-test.sh <base-url>`. It must end with "Smoke test passed"; see the
[setup guide](setup-guide.md#health-check-smoke-test-and-logs-bl-51-51).
