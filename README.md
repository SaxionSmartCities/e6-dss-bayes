# e6-dss-bayes

Decision Support System for deciding on reuse or recycle for Electrical and Electronic Equipment using a bayesian
network.

The application collects information about devices, including their condition and category, and uses a Bayesian
network to support decisions about their reuse or recycling.

## Documentation

- [Introduction to Bayesian networks](doc/bayesian-networks.md)
- [E6 Decision Support System for Lifetime Extension](doc/e6-decision-support-bayes.md)
- [Docker Deployment Guide](doc/docker-deployment.md)

## Docker deployment

For automated, containerized deployment using Docker and Docker Compose (WildFly 42 and PostgreSQL 17), see the [Docker Deployment Guide](doc/docker-deployment.md).

Quick start:

```shell
# Copy and configure environment variables
cp .env.example .env

# Place your BayesFusion license at config/jsmile.properties and model at config/e6-dss.xdsl

# Build and launch application and database
docker compose up --build -d
```

## Deployment prerequisites

- JDK 21 and Maven, with access to the repositories configured in `pom.xml`. The build also needs the
  `smile:smile-helper:1.0.0` artifact to be available to Maven; it is not included in this repository.
- A Jakarta EE-compatible WildFly installation. The project uses the WildFly 42.0.1.Final dependency BOM and
  packages the application as a WAR.
- A configured PostgreSQL 17 database and WildFly datasource bound to `java:jboss/datasources/DSS`. Database
  migrations are managed automatically by Flyway on application startup and can also be run via Maven. Versioned
  migration scripts are located in `src/main/resources/db/migration` (with copies preserved in `src/main/database`).
  Schema generation and initial data loading are not enabled in `persistence.xml`.
- A WildFly `smile` module containing the SMILE Java library and Smile Helper, with a compatible native SMILE
  library and license. These dependencies are provided by the server, not packaged in the WAR. See Smile Helper below.
- A compatible Bayesian network named `e6-dss.xdsl` in the WildFly server configuration directory
  (`jboss.server.config.dir`). `data/VentureBN.xdsl` is an example model file in the repository.
- OpenID Connect configuration supplied through MicroProfile Config or WildFly system properties:
  `nl.saxion.e6.dss.security.openid.clientId`, `nl.saxion.e6.dss.security.openid.clientSecret`,
  `nl.saxion.e6.dss.security.openid.provider.uri`, and `nl.saxion.e6.dss.security.openid.custom.admins`
  (a whitespace-separated list). Register the application's `/oauth-callback.xhtml` URL with the provider
  and keep the client secret outside source control.
- File storage and URL configuration supplied through MicroProfile Config or WildFly system properties:
  `nl.saxion.e6.dss.fileStorageRoot` for a writable file storage directory and
  `nl.saxion.e6.dss.files-url` for the file access URL.

## Maven commands

Run these commands from the project root:

```shell
mvn clean package                 # Build target/dss-app.war
mvn test                          # Run unit tests
mvn install wildfly:deploy        # Build, install, and deploy to a running WildFly server
mvn wildfly:undeploy              # Remove the deployment from WildFly
mvn verify -Pit                   # Run opt-in Failsafe integration tests against running WildFly
```

The default Maven build runs fast JUnit 5 unit tests with mocked collaborators. Integration tests against
a running WildFly server and database use Maven Failsafe and are opt-in via the `it` profile (`mvn verify -Pit`
or `-DskipITs=false`). The target server endpoint can be configured via `-Dtest.server.url=http://localhost:8080/dss-app`.

## Database migrations (Flyway)

Database migrations are managed using Flyway. Versioned migrations follow standard Flyway naming (`V<version>__<description>.sql`) and are located in `src/main/resources/db/migration`.

Current baseline migrations:
- `V000__Baseline-DSS-Schema.sql`: Complete PostgreSQL database schema and constraints.
- `V001__DSS-Seed-device-types.sql`: Seed data for device types, UNU keys, brands, and model parameter sets.

### Application-managed migrations
When deployed to WildFly, `FlywayMigrationService` runs eagerly during startup. It obtains the datasource `java:jboss/datasources/DSS` and executes any pending migrations before the application handles requests.

Configuration properties (in `META-INF/microprofile-config.properties` or environment):
- `nl.saxion.e6.dss.flyway.enabled` (default: `true`): Enable or disable automated startup migration.
- `nl.saxion.e6.dss.flyway.baselineOnMigrate` (default: `true`): Automatically baseline existing non-empty databases.
- `nl.saxion.e6.dss.flyway.baselineVersion` (default: `001`): Version assigned when baselining an existing database.
- `nl.saxion.e6.dss.flyway.locations` (default: `classpath:db/migration`): Migration script locations.
- `nl.saxion.e6.dss.flyway.table` (default: `flyway_schema_history`): Schema history table name.

### Maven plugin commands
You can also inspect and run migrations from the command line using `flyway-maven-plugin`:

```shell
mvn flyway:info                   # Show status of migrations
mvn flyway:migrate                # Apply pending migrations
mvn flyway:baseline               # Baseline an existing database
mvn flyway:repair                 # Repair schema history table
```

Override database parameters as needed:
```shell
mvn flyway:info -Ddb.host=localhost -Ddb.port=5432 -Ddb.name=dss -Ddb.user=dss -Ddb.password=dss
```

### Moving from the current database to Flyway without losing data

If you already have a running database with existing data created prior to Flyway adoption, follow these steps to transition without data loss:

#### Option 1: In-place migration (Recommended — zero downtime, no data export needed)
1. **Take a safety backup first**:
   ```shell
   pg_dump -U dss -d dss -F p -f dss_backup_before_flyway.sql
   ```
2. **Deploy the updated application**:
   - `FlywayMigrationService` has `baselineOnMigrate=true` and `baselineVersion=001` enabled by default.
   - Upon startup, Flyway detects that the database already contains existing tables and lacks a `flyway_schema_history` table.
   - It marks the current state as baselined at version `001`.
   - **No existing tables are dropped, no rows are modified, and no data is lost.**
   - All subsequent migrations (`V002`, `V003`, etc.) will execute sequentially on top of the baselined schema.

3. *(Alternative via CLI)*: You can explicitly baseline the database before deploying:
   ```shell
   mvn flyway:baseline -Dflyway.baselineVersion=001
   ```

#### Option 2: Migrating to a fresh Flyway-managed database instance
If migrating to a brand-new database or server:
1. **Export only application and user data from the source database**:
   ```shell
   pg_dump -U dss -d dss --data-only --exclude-table=flyway_schema_history -f dss_data_only.sql
   ```
2. **Initialize the target database with Flyway**:
   Deploy the application or execute:
   ```shell
   mvn flyway:migrate
   ```
   This creates all tables, sequences, and seed data (`V000` and `V001`) and initializes `flyway_schema_history`.
3. **Import existing user/device data**:
   ```shell
   psql -U dss -d dss -f dss_data_only.sql
   ```
4. **Update sequence counters** to ensure new inserts do not clash with existing IDs:
   ```sql
   SELECT setval('device_seq', (SELECT COALESCE(MAX(id), 1) FROM device));
   SELECT setval('device_analysis_seq', (SELECT COALESCE(MAX(id), 1) FROM device_analysis));
   SELECT setval('file_descriptor_seq', (SELECT COALESCE(MAX(id), 1) FROM file_descriptor));
   SELECT setval('user_seq', (SELECT COALESCE(MAX(id), 1) FROM dss_user));
   ```

## Architecture

The application is a Jakarta EE web application deployed to WildFly. Jakarta Faces pages, PrimeFaces components,
and backing beans provide the user interface. Services implement application operations, while JPA entities and
repository classes persist data through the WildFly datasource. The Bayesian backing bean loads the XDSL model and
uses SMILE to evaluate device evidence. OpenID Connect handles authentication, and a file manager stores uploaded
files on the server's filesystem.

## Project structure

- `compose.yaml` — Docker Compose stack definition for the application and PostgreSQL database.
- `Dockerfile` — Multi-stage Docker build file for packaging and configuring WildFly with native SMILE library.
- `docker` — WildFly offline provisioning CLI scripts, module definitions, and PostgreSQL initialization scripts.
- `pom.xml` — Maven dependencies, build configuration, and test profiles.
- `src/main/java/nl/saxion/e6/dss` — application code, including `web`, `service`, `repository`, `domain`,
  `security`, and supporting packages.
- `src/main/webapp` — Faces pages, web resources, and deployment descriptors.
- `src/main/resources` and `src/main/resources-filtered` — persistence configuration, messages, and filtered resources.
- `src/main/database` — PostgreSQL schema and change scripts.
- `src/test` — unit and integration tests and test configuration.
- `etc` — Wildfly module, native library, and license setup for BayesFusion Smile library.
- `data` — reference data and a Bayesian network model.
- `doc` — supporting documentation.
- `target` — generated Maven build output.

# Smile Helper

To load the native Smile library a Smile Helper library is required to prevent class loading issues. It must be placed
in the module hierarchy of Wildfly to be accessible by the application.

See the [SMILE deployment instructions](etc/README.md) for WildFly module, native library, and license setup.