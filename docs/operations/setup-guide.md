# Setup Guide

Status: walking skeleton (BL-22, #22). Docker Compose, database and seed data are added by later
items (#46, #20, #21) and documented here when they exist.

## Prerequisites

- JDK 21 (e.g. Eclipse Temurin 21). Check with `java -version`.
- Git. Maven does **not** need to be installed: the Maven Wrapper (`./mvnw`) downloads it.

## Build and test

```bash
git clone https://github.com/University-Help-Desk/it-helpdesk-system.git
cd it-helpdesk-system
./mvnw verify          # Windows: mvnw.cmd verify
```

`verify` compiles the code and runs all automated tests. Test reports are written to
`target/surefire-reports/`.

## Run

```bash
./mvnw spring-boot:run
```

- Home page: <http://localhost:8080/>
- Health check: <http://localhost:8080/actuator/health> returns `{"status":"UP", ...}`

To use another port: `./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081`.

## Troubleshooting

| Symptom | Cause / fix |
|---|---|
| `release version 21 not supported` | The active JDK is older than 21. Point `JAVA_HOME` to JDK 21. |
| `Port 8080 was already in use` | Stop the other process or run on another port (see above). |
