---
sessionId: session-261209-155602-1bl3
---

# Requirements

### Overview & Goals
The primary objective of this task is to containerize the `e6-dss-app` application, transitioning it from host-dependent, manual deployment steps to an automated, reproducible, and isolated multi-container stack. This initiative maximizes systemic utility across development, staging, and production environments by:
- Eliminating host environment discrepancies (JDK 21, local WildFly 36 configuration, architecture-specific shared libraries).
- Minimizing setup friction and cognitive overhead for developers and operators through a single-command startup (`docker compose up --build`).
- Ensuring deterministic execution by embedding the native Linux Bayesian SMILE runtime and automated database migrations.
- Guarding system stability and avoiding native JVM crashes caused by missing libraries or configuration drift.

### Scope
#### In Scope
- **Multi-stage Dockerfile**: Building the application cleanly within a standard Java 21 build container and packaging it into a hardened WildFly 36 runtime image.
- **Native Library & Module Integration**: Integrating `libjsmile.so`, `jsmile-2.2.0.jar`, and `smile-helper-1.0.0.jar` into WildFly's module system and configuration directory.
- **WildFly Provisioning**: Automating WildFly configuration via offline JBoss CLI scripts (PostgreSQL JDBC driver module, `java:jboss/datasources/DSS` datasource, and JNDI string bindings).
- **Multi-Container Orchestration (`compose.yaml`)**: Defining coordinated services for the WildFly application server and PostgreSQL database, complete with volume persistence and health checks.
- **Environment & Configuration Templates**: Creating `.env.example` and configuration mounts for the SMILE license (`jsmile.properties`) and Bayesian model (`e6-dss.xdsl`).
- **Database Schema Automation**: Mounting and ordering SQL migration scripts to initialize PostgreSQL automatically upon first startup.

#### Out of Scope
- Modifying core application Java source code or altering business logic.
- Deploying a production OpenID Connect provider (Keycloak or Entra ID) within the basic compose stack; external OIDC endpoints are configured via environment variables.
- Modifying the underlying Bayesian network mathematical model.

### User Stories
- **As a Developer**, I want to launch the complete application and database environment using `docker compose up` so that I can immediately test and develop without configuring local WildFly, PostgreSQL, or native shared libraries.
- **As a Systems Operator**, I want immutable, reproducible container images that load configuration from environment variables and volume mounts so that deployments are consistent, secure, and resilient against server drift.
- **As a Domain Researcher**, I want the Bayesian inference engine and device image storage to persist reliably across container restarts without manual re-initialization.

### Functional Requirements
- **Automated Compilation & Assembly**: The Docker build process must automatically install the local `etc/smile-helper-1.0.0.jar` artifact, resolve the BayesFusion Maven repository, download the 64-bit Linux native library (`libjsmile.so`), and package `target/dss-app.war`.
- **WildFly Datasource Binding**: WildFly must expose `java:jboss/datasources/DSS` linked to the PostgreSQL service using dynamic environment variables (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`).
- **JNDI Resource Binding**: WildFly must bind `java:global/dss-app/fileStorageRoot` to an internal writable path (e.g., `/opt/jboss/wildfly/standalone/data/storage`) and `java:global/dss-app/files-url` to the configured URL endpoint.
- **SMILE Engine Activation**: The WildFly container must provide the `smile` module to the deployed WAR and place `libjsmile.so`, `jsmile.properties`, and `e6-dss.xdsl` in `jboss.server.config.dir` (`/opt/jboss/wildfly/standalone/configuration/`).
- **Database Auto-Seeding**: The PostgreSQL container must execute all schema and migration scripts in `src/main/database/` on initial initialization before the application container attempts connection.
- **Graceful Lifecycle Management**: The application container must wait for the database container to become healthy before starting WildFly.

### Non-Functional Requirements
- **Build Efficiency & Resource Conservation**: Utilize multi-stage builds and Docker layer caching so incremental code changes do not re-download unchanged Maven dependencies.
- **Security & Secret Hygiene**: Sensitive parameters (database passwords, OIDC client secrets, academic SMILE licenses) must never be baked into image layers; they must be supplied via runtime environment variables and volume mounts.
- **Operational Reliability**: Use offline CLI provisioning during image construction to avoid race conditions or failed runtime configuration scripts.

# Technical Design

### Current Implementation
The application is a Jakarta EE 10 application deployed as a WAR on WildFly 36.0.1.Final, requiring:
- **Runtime**: Java 21 (`<maven.compiler.release>21</maven.compiler.release>`).
- **Database**: PostgreSQL with datasource bound to `java:jboss/datasources/DSS` (configured in `src/main/resources/META-INF/persistence.xml`).
- **Native Library & Custom Module**: BayesFusion SMILE library using native JNI code (`jsmile.dll` on Windows, `libjsmile.so` on Linux). `SmileHelper.java` loads the library dynamically from `jboss.server.config.dir` and requires `jsmile.properties` license in the same folder. `src/main/webapp/WEB-INF/jboss-deployment-structure.xml` declares a dependency on WildFly module `smile`.
- **JNDI Bindings**: Injected via `@Resource` in `FileManager.java` and `PublicFileServlet.java` (`java:global/dss-app/fileStorageRoot` and `java:global/dss-app/files-url`).
- **Bayesian Network File**: `BayesService.java` reads `e6-dss.xdsl` directly from `jboss.server.config.dir`.
- **Security**: MicroProfile Config properties in `OpenIDSecurityConfiguration.java` (`nl.saxion.e6.dss.security.openid.*`).

Currently, deployment requires manual WildFly directory copying, manual driver installation, host database creation, and local execution of SQL scripts.

### Key Decisions
1. **Multi-Stage Dockerfile (Build Isolation)**:
   - *Decision*: Use `maven:3.9-eclipse-temurin-21` for compilation and `quay.io/wildfly/wildfly:36.0.1.Final-jdk21` for the runtime container.
   - *Rationale*: Eliminates host dependencies and guarantees repeatable compilation across architectures while keeping the production runtime image small and free of compiler bloat.
2. **Offline WildFly Configuration via Embedded Server CLI**:
   - *Decision*: Execute `/opt/jboss/wildfly/bin/jboss-cli.sh` using `embed-server` during image build rather than at startup.
   - *Rationale*: Pre-baking datasources, drivers, and JNDI bindings into `standalone.xml` maximizes startup speed, ensures failure at build time rather than deploy time, and supports runtime parameter substitution via `${env.VAR:default}` syntax.
3. **Module-Based Native SMILE Packaging**:
   - *Decision*: Extract `libjsmile.so` via Maven's `linux64` profile during build, copy it to `/opt/jboss/wildfly/standalone/configuration/`, and register the `smile` module with `jsmile-2.2.0.jar` and `smile-helper-1.0.0.jar`.
   - *Rationale*: Satisfies `jboss-deployment-structure.xml` requirements cleanly without modifying application source code.
4. **Volume Mounts for Sensitive / Mutable Assets**:
   - *Decision*: Mount `jsmile.properties`, `e6-dss.xdsl`, and the storage directory (`/opt/jboss/wildfly/standalone/data/storage`) via host volumes.
   - *Rationale*: Prevents license leakage into image registries, enables license renewals without rebuilding images, and preserves uploaded device inspection images across deployments.

### Proposed Changes
1. **Docker Build Artifacts (`docker/`)**:
   - `docker/wildfly/configure-wildfly.cli`: CLI script to install PostgreSQL JDBC driver, configure datasource `DSS`, and register JNDI bindings.
   - `docker/wildfly/modules/smile/`: Module descriptor (`module.xml`) linking SMILE jars.
   - `docker/postgres/init/01-init-schema.sql`: Aggregated or chained initialization scripts from `src/main/database/`.
2. **Multi-Stage `Dockerfile`**:
   - Stage 1 installs local `etc/smile-helper-1.0.0.jar` into Maven repo, runs `mvn clean package -DnativeSuffix=linux64 -DskipTests`, producing `dss-app.war` and unpacking `libjsmile.so`.
   - Stage 2 copies PostgreSQL driver and module files, executes offline CLI configuration, copies `dss-app.war` to deployment folder, and sets permissions.
3. **Orchestration (`compose.yaml` and `.env.example`)**:
   - Service `db`: `postgres:16-alpine` with healthcheck (`pg_isready`), persistent volume `pg_data`, and initialization scripts.
   - Service `app`: Built from `Dockerfile`, dependent on `db` condition `service_healthy`, port mapping `8080:8080` and `9990:9990`, environment variables, and config volume mounts.

### File Structure
```text
e6-dss-app/
├── Dockerfile                           # Multi-stage Docker build file
├── compose.yaml                         # Compose specification for app and db
├── .env.example                         # Environment configuration template
├── .dockerignore                        # Excludes build caches and local artifacts
├── docker/
│   ├── wildfly/
│   │   ├── configure-wildfly.cli        # JBoss CLI offline setup script
│   │   └── modules/
│   │       └── smile/
│   │           └── module.xml           # JBoss module descriptor for SMILE
│   └── postgres/
│       └── init/
│           └── 00-init-dss-database.sh  # Script to run all SQL migrations sequentially
└── doc/
    └── docker-deployment.md             # Developer runbook and operational guide
```

### Architecture Diagram
```mermaid
graph TD
    subgraph Host["Host Machine / Environment"]
        ENV[".env Configuration"]
        VOL_CFG["./config/jsmile.properties<br/>./config/e6-dss.xdsl"]
        VOL_DATA["Named Volume: dss_storage"]
        VOL_PG["Named Volume: pg_data"]
    end

    subgraph Compose["Docker Compose Network: dss-net"]
        subgraph AppContainer["WildFly Container: app (Port 8080, 9990)"]
            WAR["ROOT.war (dss-app)"]
            MODULES["WildFly Modules<br/>org.postgresql & smile"]
            CONFIG["standalone/configuration/<br/>libjsmile.so & jsmile.properties & e6-dss.xdsl"]
            STORAGE["/opt/jboss/wildfly/standalone/data/storage"]
        end

        subgraph DBContainer["PostgreSQL Container: db (Port 5432)"]
            PGSQL["PostgreSQL 16 Engine"]
            INIT["docker-entrypoint-initdb.d/"]
        end
    end

    ENV -->|Injects Env Vars| AppContainer
    ENV -->|Injects Env Vars| DBContainer
    VOL_CFG -->|Mount| CONFIG
    VOL_DATA -->|Mount| STORAGE
    VOL_PG -->|Mount| PGSQL

    AppContainer -->|JDBC: java:jboss/datasources/DSS| DBContainer
    WAR -->|JNI Calls| CONFIG
    WAR -->|JNDI Lookup| STORAGE
```

### Risks & Mitigations
- **Native Library Architecture Incompatibility**: If deployed on ARM64 hosts (e.g. Apple Silicon Macs), the `linux64` SMILE library requires x86_64 emulation.
  - *Mitigation*: Specify `--platform linux/amd64` in `compose.yaml` and `Dockerfile` to enforce Rosetta / QEMU emulation where needed, ensuring binary compatibility.
- **Missing License File Causes Immediate WildFly Crash**: The BayesFusion native library causes a hard JVM termination if `jsmile.properties` is missing or invalid.
  - *Mitigation*: Provide `etc/jsmile.example.properties` as a clear starting point, add a pre-flight startup verification check, and document license acquisition and formatting in the deployment runbook.
- **Database Startup Race Condition**: WildFly deploying the application before PostgreSQL is accepting connections.
  - *Mitigation*: Use PostgreSQL container `healthcheck` (`pg_isready -U dss`) and `depends_on: { db: { condition: service_healthy } }` in Compose.

# Testing

### Validation Approach
Verification focuses on end-to-end container readiness, automated build integrity, runtime module accessibility, and seamless integration between WildFly, PostgreSQL, and native libraries without human intervention.

### Key Scenarios
1. **Multi-Stage Build Execution**:
   - Execute `docker build --tag dss-app:latest .` to verify that `smile-helper-1.0.0.jar` installs into the container Maven repository, dependencies resolve, the Linux native library (`libjsmile.so`) unzips, and the final image contains no build-stage tools.
2. **Cold-Start Stack Launch**:
   - Execute `docker compose up -d` with a clean environment.
   - Verify that the `db` service passes health checks (`pg_isready`), SQL migrations execute in chronological order, and the `app` container starts only after the database is healthy.
3. **Datasource and JNDI Resolution**:
   - Check WildFly logs (`docker compose logs app`) to verify datasource `java:jboss/datasources/DSS` connects successfully to PostgreSQL.
   - Verify JNDI string bindings `java:global/dss-app/fileStorageRoot` and `java:global/dss-app/files-url` are created without naming subsystem warnings.
4. **SMILE Native Loading & Bayesian Evaluation**:
   - Access `http://localhost:8080/device-registration.xhtml`.
   - Confirm in container logs that `SmileHelper` loads `libjsmile.so` and `jsmile.properties` from `/opt/jboss/wildfly/standalone/configuration/` without crashing the JVM.
5. **Data and File Persistence**:
   - Create a test record and upload a device image.
   - Restart the stack with `docker compose down && docker compose up -d`.
   - Verify that database records in PostgreSQL and uploaded files in the storage volume persist across container lifecycles.

### Edge Cases
- **Missing or Expired SMILE License**:
  - Verify container logs provide clear diagnostics when `jsmile.properties` is missing instead of an unexplained container exit.
- **Database Restart / Connection Recovery**:
  - Restart the `db` container while `app` is running (`docker compose restart db`) to confirm WildFly's connection pool recovers cleanly upon reconnect.
- **Permission Boundaries on Storage Volume**:
  - Ensure the internal directory `/opt/jboss/wildfly/standalone/data/storage` is owned by user `jboss` (UID 1000) so uploads do not fail with `AccessDeniedException`.

# Delivery Steps

###   Step 1: Create WildFly CLI configuration and database initialization scripts
WildFly offline CLI provisioning script and database initialization sequences are defined and validated for container integration.

- Create `docker/wildfly/configure-wildfly.cli` to execute an embedded-server provisioning workflow adding the PostgreSQL JDBC driver module (`org.postgresql`), defining datasource `java:jboss/datasources/DSS`, and binding JNDI strings `java:global/dss-app/fileStorageRoot` and `java:global/dss-app/files-url`.
- Structure the database initialization strategy by creating an assembly script in `docker/postgres/init/` that chains `src/main/database/2025-10-06-InitialSchemeWithDataData.sql` and all subsequent incremental migration scripts in chronological order.
- Define the WildFly module directory layout in `docker/wildfly/modules/` incorporating `etc/module.xml` and referencing `jsmile-2.2.0.jar` and `smile-helper-1.0.0.jar`.

###   Step 2: Implement multi-stage Dockerfile with native library integration
A reproducible multi-stage Dockerfile builds the WAR artifact, fetches Linux native dependencies, and provisions the WildFly runtime.

- Implement Stage 1 (`builder`) in `Dockerfile` based on `maven:3.9-eclipse-temurin-21` to install `etc/smile-helper-1.0.0.jar` into the local Maven cache, build `target/dss-app.war`, and unpack the Linux 64-bit native SMILE library (`libjsmile.so`) using the `linux64` profile.
- Implement Stage 2 (`runtime`) based on `quay.io/wildfly/wildfly:36.0.1.Final-jdk21`, copying the PostgreSQL JDBC driver jar and module definition into WildFly's module hierarchy.
- Run `jboss-cli.sh --file=configure-wildfly.cli` offline during image build to bake configuration into `standalone.xml`, eliminating startup lag and runtime failure modes.
- Copy `libjsmile.so`, `data/VentureBN.xdsl` (as default `e6-dss.xdsl`), and `dss-app.war` into WildFly deployments, and establish `/opt/jboss/wildfly/standalone/data/storage` with proper `jboss` user permissions.

###   Step 3: Create Docker Compose orchestration and environment templates
A multi-container orchestration stack via Docker Compose allows one-command deployment of both the application and database services.

- Create `compose.yaml` declaring the `app` service (built from `Dockerfile`) and the `db` service (`postgres:16-alpine`) attached to an isolated internal bridge network.
- Configure persistent named volumes: `pg_data` for PostgreSQL persistence and `dss_storage` for application file uploads.
- Define volume mounts for runtime configuration injection: `./config/jsmile.properties` and `./config/e6-dss.xdsl` into `/opt/jboss/wildfly/standalone/configuration/`.
- Provide a documented `.env.example` file exposing database credentials, storage paths, and MicroProfile OpenID Connect configuration parameters (`NL_SAXION_E6_DSS_SECURITY_OPENID_*`).

###   Step 4: Define health checks, smoke tests, and operational documentation
Container health checks, smoke-testing workflows, and operational runbooks are established.

- Configure Docker health checks for the `db` container (`pg_isready`) and the `app` container (HTTP probe on port 8080 targeting health/readiness endpoints).
- Validate end-to-end container startup, database schema application, and Bayesian inference execution using the test license and model.
- Document operational workflows in `doc/docker-deployment.md` covering environment setup, initial secret injection, volume backups, and log inspection.