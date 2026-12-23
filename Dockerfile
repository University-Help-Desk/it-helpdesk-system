# BL-47 (#46): multi-stage image. Build stage: JDK 21 + Maven Wrapper. Runtime stage: JRE 21 only, non-root.

# ---- Build stage -----------------------------------------------------------------------------
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /workspace

# Dependency layer: re-used by the Docker cache until pom.xml or the wrapper changes.
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -ntp dependency:go-offline

# Sources change most often, so they are copied last. Tests run in CI before this image is built.
COPY src/ src/
# The jar is copied to a fixed name first, so the ENTRYPOINT does not depend on the version in pom.xml.
RUN ./mvnw -B -ntp -o package -DskipTests \
    && cp target/it-helpdesk-system-*.jar target/application.jar \
    && java -Djarmode=tools -jar target/application.jar extract --layers --destination target/extracted

# ---- Runtime stage ---------------------------------------------------------------------------
FROM eclipse-temurin:21-jre-alpine AS runtime

ARG VERSION=dev
ARG REVISION=unknown
LABEL org.opencontainers.image.title="it-helpdesk-system" \
      org.opencontainers.image.description="IT Help Desk and Service Request Workflow" \
      org.opencontainers.image.source="https://github.com/University-Help-Desk/it-helpdesk-system" \
      org.opencontainers.image.version="${VERSION}" \
      org.opencontainers.image.revision="${REVISION}"

# Unprivileged user with a fixed UID/GID; the application never runs as root.
RUN addgroup -S -g 10001 helpdesk && adduser -S -u 10001 -G helpdesk -h /app helpdesk
WORKDIR /app

# Layers ordered from least to most frequently changing.
COPY --from=build --chown=helpdesk:helpdesk /workspace/target/extracted/dependencies/ ./
COPY --from=build --chown=helpdesk:helpdesk /workspace/target/extracted/spring-boot-loader/ ./
COPY --from=build --chown=helpdesk:helpdesk /workspace/target/extracted/snapshot-dependencies/ ./
COPY --from=build --chown=helpdesk:helpdesk /workspace/target/extracted/application/ ./

USER helpdesk:helpdesk

# Container-aware JVM defaults; override with JAVA_TOOL_OPTIONS at run time.
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError"
ENV SERVER_PORT=8080
EXPOSE 8080

HEALTHCHECK --interval=15s --timeout=3s --start-period=40s --retries=5 \
    CMD wget -q -O /dev/null "http://localhost:${SERVER_PORT}/actuator/health" || exit 1

ENTRYPOINT ["java", "-jar", "application.jar"]
