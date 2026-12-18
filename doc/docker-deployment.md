# Docker Deployment and Operational Runbook

### Overview
This operational guide outlines the architecture, configuration, lifecycle management, and validation procedures for the containerized `e6-dss-app` application and its associated PostgreSQL 17 database service.

---

### Prerequisites
- **Docker Engine**: Version 24.0 or later with Docker Compose v2.
- **System Memory**: Minimum 4 GB of RAM allocated to the Docker daemon.
- **BayesFusion SMILE License**: A valid academic or commercial license file (`jsmile.properties`).
- **Bayesian Network Model**: Network specification file (`e6-dss.xdsl`), typically based on `data/VentureBN.xdsl`.

---

### Architecture & Service Topology
The stack comprises two containerized services orchestrated over an isolated bridge network (`dss-net`):

1. **`db` (`postgres:17-alpine`)**:
   - Stores device records, lookup tables, sequence numbers, and user profiles.
   - Automatically executes versioned migration scripts from `src/main/database/` (applying baseline schema `V000__*` and seed data `V001__*`) via `docker/postgres/init/00-init-dss-database.sh`.
   - Data persists across restarts via named volume `dss_pg_data`.
2. **`app` (`dss-app:latest`)**:
   - Multi-stage image running WildFly 42.0.1.Final on Eclipse Temurin JDK 21.
   - Pre-configured offline with the PostgreSQL JDBC driver (`org.postgresql`), datasource `java:jboss/datasources/DSS`, file storage system properties, and the SMILE module.
   - Automatically executes Flyway database migrations (`FlywayMigrationService`) on startup against `java:jboss/datasources/DSS`.
   - Uploaded device photos persist via named volume `dss_storage_data`.
   - Depends on the `db` service passing health checks (`pg_isready`) before launching.

---

### Environment Setup

#### 1. Configuration File
Copy the environment template and customize settings:
```shell
cp .env.example .env
```

Key environment parameters:
- `DB_NAME`, `DB_USER`, `DB_PASSWORD`: PostgreSQL database credentials.
- `DB_PORT`: Host port mapping for PostgreSQL (default: `5432`).
- `APP_PORT`: Web port for application access (default: `8080`).
- `MGMT_PORT`: WildFly management console port (default: `9990`).
- `FILE_STORAGE_ROOT`: Container-internal path for file storage (default: `/opt/jboss/wildfly/standalone/data/storage`).
- `FILES_URL`: Browser prefix URL for public asset retrieval (default: `/dss-app/files`).
- `NL_SAXION_E6_DSS_SECURITY_OPENID_*`: OpenID Connect credentials for identity provider integration.

#### 2. Model & License Provisioning
Create or ensure the host `./config` directory contains your assets:
- `./config/jsmile.properties`: Your active BayesFusion license key.
- `./config/e6-dss.xdsl`: The Bayesian inference network model.

---

### Deployment & Lifecycle Commands

#### Launch Stack
Build images and start services in the background:
```shell
docker compose up --build -d
```

#### Monitor Startup & Logs
Follow application logs to verify deployment and datasource binding:
```shell
docker compose logs -f app
```

Follow database initialization logs:
```shell
docker compose logs -f db
```

#### Check Health Status
```shell
docker compose ps
```

#### Stop Stack
Stop running containers while preserving all database records and file uploads:
```shell
docker compose down
```

#### Complete Reset (Data Wipe)
Stop containers and delete persistent volumes:
```shell
docker compose down -v
```

---

### Smoke Verification Workflow
1. **Web Accessibility**: Access `http://localhost:8080/dss-app/` in your browser.
2. **Device Registration & Inference**: Navigate to `http://localhost:8080/dss-app/device-registration.xhtml` and register a test inspection record.
3. **Image Upload Validation**: Attach a photo to verify that `FileManager` writes to the `dss_storage` volume.
4. **Data Persistence Test**:
   ```shell
   docker compose restart
   ```
   Refresh the page to confirm previous records and uploaded images remain intact.

---

### Backup and Maintenance

#### Database Migrations & Transitioning Existing Databases
The application manages database schema and seed data via Flyway.
- **On existing volumes (`dss_pg_data`)**: The application baselines at version `001` automatically without altering or deleting existing tables, rows, or uploaded files (`baselineOnMigrate=true`).
- **On fresh volumes**: Flyway applies `V000__Baseline-DSS-Schema.sql` and `V001__DSS-Seed-device-types.sql`.
- **To apply new migrations**: Place `V002__*.sql` in `src/main/resources/db/migration/` and rebuild/restart the `app` container.

#### Database Backup
```shell
docker compose exec db pg_dump -U dss -d dss > dss_backup.sql
```

#### Database Restore
```shell
cat dss_backup.sql | docker compose exec -T db psql -U dss -d dss
```

#### Storage Volume Backup
```shell
docker run --rm -v dss_storage_data:/storage -v $(pwd):/backup alpine tar czf /backup/dss_storage_backup.tar.gz -C /storage .
```
