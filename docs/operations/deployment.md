# Deployment

Status: placeholder. To document the release workflow, the test environment, manual approval step,
health check and smoke test.

## Container image and Compose (BL-47, #46)

The application is packaged by the multi-stage `Dockerfile` (JDK 21 build stage with `./mvnw`,
JRE 21 runtime stage, non-root user `helpdesk`, UID 10001, image `HEALTHCHECK` on
`/actuator/health`). `compose.yaml` starts the application and PostgreSQL, both with health checks;
the application waits for a healthy database. All configuration comes from environment variables
(`.env`, template `.env.example`). Commands, reset (`docker compose down -v`) and limits are in the
[setup guide](setup-guide.md#run-with-docker-compose-bl-47-46). Publishing the image to GHCR,
the manual approval step and the smoke test are still to be documented here.
