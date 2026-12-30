# Licenses and Dependencies

Work item #59 (CC-46). Libraries that are part of the delivered application (compile and runtime scope), read from the
Maven metadata on 2026-12-30 with

```bash
./mvnw org.codehaus.mojo:license-maven-plugin:2.4.0:add-third-party -Dlicense.excludedScopes=test
```

The licenses are the ones that each project declares in its own metadata. "or" means that the user may choose.

| License | Libraries |
|---|---|
| Apache-2.0 | 86 |
| EDL-1.0 (BSD-3-Clause) | 7 |
| MIT | 3 |
| EPL-2.0 or LGPL-2.1 | 2 |
| EPL-2.0 or GPL-2.0 with Classpath Exception | 2 |
| EDL-1.0 (BSD-3-Clause) or EPL-2.0 | 1 |
| BSD-3-Clause | 1 |
| EPL-2.0 | 1 |
| BSD-2-Clause or CC0 / public domain | 1 |
| BSD-2-Clause | 1 |
| **Total** | **105** |

The application uses the libraries unchanged. The repository has no license file of its own: it is a private course
project, so no permission for other uses is given.

## Other components

| Component | Use | License |
|---|---|---|
| Eclipse Temurin 21 (`eclipse-temurin:21-jdk-alpine`, `21-jre-alpine`) | Build and runtime image | GPL-2.0 with Classpath Exception |
| PostgreSQL 17 (`postgres:17-alpine`) | Database image | PostgreSQL License |
| Testcontainers, JUnit, Mockito, AssertJ, JaCoCo and other test libraries | Only for building and testing, not delivered | See their projects |

## All 105 libraries

| Library | Version | License |
|---|---|---|
| `ch.qos.logback:logback-classic` | 1.6.6 | EPL-2.0 or LGPL-2.1 |
| `ch.qos.logback:logback-core` | 1.6.6 | EPL-2.0 or LGPL-2.1 |
| `com.fasterxml.jackson.core:jackson-annotations` | 2.21 | Apache-2.0 |
| `com.fasterxml:classmate` | 1.8.0 | Apache-2.0 |
| `com.sun.istack:istack-commons-runtime` | 4.1.2 | EDL-1.0 (BSD-3-Clause) |
| `com.zaxxer:HikariCP` | 7.1.0 | Apache-2.0 |
| `commons-logging:commons-logging` | 1.4.0 | Apache-2.0 |
| `io.micrometer:micrometer-commons` | 1.18.0 | Apache-2.0 |
| `io.micrometer:micrometer-core` | 1.18.0 | Apache-2.0 |
| `io.micrometer:micrometer-jakarta9` | 1.18.0 | Apache-2.0 |
| `io.micrometer:micrometer-observation` | 1.18.0 | Apache-2.0 |
| `jakarta.activation:jakarta.activation-api` | 2.1.4 | EDL-1.0 (BSD-3-Clause) |
| `jakarta.annotation:jakarta.annotation-api` | 3.0.0 | EPL-2.0 or GPL-2.0 with Classpath Exception |
| `jakarta.inject:jakarta.inject-api` | 2.0.1 | Apache-2.0 |
| `jakarta.persistence:jakarta.persistence-api` | 3.2.0 | EDL-1.0 (BSD-3-Clause) or EPL-2.0 |
| `jakarta.transaction:jakarta.transaction-api` | 2.0.1 | EPL-2.0 or GPL-2.0 with Classpath Exception |
| `jakarta.validation:jakarta.validation-api` | 3.1.1 | Apache-2.0 |
| `jakarta.xml.bind:jakarta.xml.bind-api` | 4.0.5 | EDL-1.0 (BSD-3-Clause) |
| `net.bytebuddy:byte-buddy` | 1.18.17 | Apache-2.0 |
| `org.antlr:antlr4-runtime` | 4.13.2 | BSD-3-Clause |
| `org.apache.logging.log4j:log4j-api` | 2.26.1 | Apache-2.0 |
| `org.apache.logging.log4j:log4j-to-slf4j` | 2.26.1 | Apache-2.0 |
| `org.apache.tomcat.embed:tomcat-embed-core` | 11.0.27 | Apache-2.0 |
| `org.apache.tomcat.embed:tomcat-embed-el` | 11.0.27 | Apache-2.0 |
| `org.apache.tomcat.embed:tomcat-embed-websocket` | 11.0.27 | Apache-2.0 |
| `org.aspectj:aspectjweaver` | 1.9.27 | EPL-2.0 |
| `org.attoparser:attoparser` | 2.0.10.RELEASE | Apache-2.0 |
| `org.checkerframework:checker-qual` | 3.55.1 | MIT |
| `org.eclipse.angus:angus-activation` | 2.0.3 | EDL-1.0 (BSD-3-Clause) |
| `org.flywaydb:flyway-core` | 12.11.0 | Apache-2.0 |
| `org.flywaydb:flyway-database-postgresql` | 12.11.0 | Apache-2.0 |
| `org.glassfish.jaxb:jaxb-core` | 4.0.9 | EDL-1.0 (BSD-3-Clause) |
| `org.glassfish.jaxb:jaxb-runtime` | 4.0.9 | EDL-1.0 (BSD-3-Clause) |
| `org.glassfish.jaxb:txw2` | 4.0.9 | EDL-1.0 (BSD-3-Clause) |
| `org.hdrhistogram:HdrHistogram` | 2.2.2 | BSD-2-Clause or CC0 / public domain |
| `org.hibernate.models:hibernate-models` | 1.1.2 | Apache-2.0 |
| `org.hibernate.orm:hibernate-core` | 7.4.15.Final | Apache-2.0 |
| `org.hibernate.validator:hibernate-validator` | 9.1.6.Final | Apache-2.0 |
| `org.jboss.logging:jboss-logging` | 3.6.3.Final | Apache-2.0 |
| `org.jspecify:jspecify` | 1.0.1 | Apache-2.0 |
| `org.postgresql:postgresql` | 42.7.14 | BSD-2-Clause |
| `org.slf4j:jul-to-slf4j` | 2.0.20 | MIT |
| `org.slf4j:slf4j-api` | 2.0.20 | MIT |
| `org.springframework.boot:spring-boot` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-actuator` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-actuator-autoconfigure` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-autoconfigure` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-data-commons` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-data-jpa` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-flyway` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-health` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-hibernate` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-http-converter` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-jackson` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-jdbc` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-jpa` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-micrometer-metrics` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-micrometer-observation` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-persistence` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-security` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-servlet` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-sql` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-starter` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-starter-actuator` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-starter-data-jpa` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-starter-flyway` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-starter-jackson` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-starter-jdbc` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-starter-logging` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-starter-micrometer-metrics` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-starter-security` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-starter-thymeleaf` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-starter-tomcat` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-starter-tomcat-runtime` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-starter-validation` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-starter-webmvc` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-thymeleaf` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-tomcat` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-transaction` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-validation` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-web-server` | 4.2.0 | Apache-2.0 |
| `org.springframework.boot:spring-boot-webmvc` | 4.2.0 | Apache-2.0 |
| `org.springframework.data:spring-data-commons` | 4.2.0 | Apache-2.0 |
| `org.springframework.data:spring-data-jpa` | 4.2.0 | Apache-2.0 |
| `org.springframework.security:spring-security-config` | 7.2.0 | Apache-2.0 |
| `org.springframework.security:spring-security-core` | 7.2.0 | Apache-2.0 |
| `org.springframework.security:spring-security-crypto` | 7.2.0 | Apache-2.0 |
| `org.springframework.security:spring-security-web` | 7.2.0 | Apache-2.0 |
| `org.springframework:spring-aop` | 7.1.0 | Apache-2.0 |
| `org.springframework:spring-aspects` | 7.1.0 | Apache-2.0 |
| `org.springframework:spring-beans` | 7.1.0 | Apache-2.0 |
| `org.springframework:spring-context` | 7.1.0 | Apache-2.0 |
| `org.springframework:spring-core` | 7.1.0 | Apache-2.0 |
| `org.springframework:spring-expression` | 7.1.0 | Apache-2.0 |
| `org.springframework:spring-jdbc` | 7.1.0 | Apache-2.0 |
| `org.springframework:spring-orm` | 7.1.0 | Apache-2.0 |
| `org.springframework:spring-tx` | 7.1.0 | Apache-2.0 |
| `org.springframework:spring-web` | 7.1.0 | Apache-2.0 |
| `org.springframework:spring-webmvc` | 7.1.0 | Apache-2.0 |
| `org.thymeleaf:thymeleaf` | 3.1.7.RELEASE | Apache-2.0 |
| `org.thymeleaf:thymeleaf-spring6` | 3.1.7.RELEASE | Apache-2.0 |
| `org.unbescape:unbescape` | 1.1.8.RELEASE | Apache-2.0 |
| `org.yaml:snakeyaml` | 2.7 | Apache-2.0 |
| `tools.jackson.core:jackson-core` | 3.1.8 | Apache-2.0 |
| `tools.jackson.core:jackson-databind` | 3.1.8 | Apache-2.0 |
