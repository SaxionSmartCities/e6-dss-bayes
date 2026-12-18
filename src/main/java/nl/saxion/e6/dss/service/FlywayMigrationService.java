package nl.saxion.e6.dss.service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.ejb.TransactionManagement;
import jakarta.ejb.TransactionManagementType;
import jakarta.inject.Inject;
import javax.sql.DataSource;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.output.MigrateResult;
import org.slf4j.Logger;

/**
 * EJB Singleton that runs Flyway database migrations at application startup.
 * Uses BEAN transaction management so that Flyway manages its own JDBC transactions
 * independently of JTA container-managed transactions.
 *
 * @author Jaap Reitsma
 */
@Singleton
@Startup
@TransactionManagement(TransactionManagementType.BEAN)
public class FlywayMigrationService {

    @Inject
    private Logger logger;

    @Resource(lookup = "java:jboss/datasources/DSS")
    private DataSource dataSource;

    @Inject
    @ConfigProperty(name = "nl.saxion.e6.dss.flyway.enabled", defaultValue = "true")
    private boolean enabled = true;

    @Inject
    @ConfigProperty(name = "nl.saxion.e6.dss.flyway.baselineOnMigrate", defaultValue = "true")
    private boolean baselineOnMigrate = true;

    @Inject
    @ConfigProperty(name = "nl.saxion.e6.dss.flyway.baselineVersion", defaultValue = "001")
    private String baselineVersion = "001";

    @Inject
    @ConfigProperty(name = "nl.saxion.e6.dss.flyway.locations", defaultValue = "classpath:db/migration")
    private String locations = "classpath:db/migration";

    @Inject
    @ConfigProperty(name = "nl.saxion.e6.dss.flyway.table", defaultValue = "flyway_schema_history")
    private String table = "flyway_schema_history";

    @PostConstruct
    public void init() {
        if (!enabled) {
            if (logger != null) {
                logger.info("Flyway database migrations are disabled via configuration (nl.saxion.e6.dss.flyway.enabled=false).");
            }
            return;
        }

        if (dataSource == null) {
            if (logger != null) {
                logger.warn("DataSource java:jboss/datasources/DSS is not available; skipping Flyway database migration.");
            }
            return;
        }

        migrate();
    }

    public MigrateResult migrate() {
        if (logger != null) {
            logger.info("Initializing Flyway database migration (locations={}, baselineOnMigrate={}, baselineVersion={})...",
                    locations, baselineOnMigrate, baselineVersion);
        }

        try {
            String[] locArray = locations.split(",");
            for (int i = 0; i < locArray.length; i++) {
                locArray[i] = locArray[i].trim();
            }

            Flyway flyway = Flyway.configure(getClass().getClassLoader())
                    .dataSource(dataSource)
                    .locations(locArray)
                    .baselineOnMigrate(baselineOnMigrate)
                    .baselineVersion(baselineVersion)
                    .table(table)
                    .load();

            MigrateResult result = flyway.migrate();
            if (logger != null) {
                logger.info("Flyway database migration completed successfully. Applied {} migration(s). Target schema version: {}",
                        result.migrationsExecuted, result.targetSchemaVersion);
            }
            return result;
        } catch (Exception e) {
            if (logger != null) {
                logger.error("Flyway database migration failed!", e);
            }
            throw new IllegalStateException("Flyway database migration failed: " + e.getMessage(), e);
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isBaselineOnMigrate() {
        return baselineOnMigrate;
    }

    public void setBaselineOnMigrate(boolean baselineOnMigrate) {
        this.baselineOnMigrate = baselineOnMigrate;
    }

    public String getBaselineVersion() {
        return baselineVersion;
    }

    public void setBaselineVersion(String baselineVersion) {
        this.baselineVersion = baselineVersion;
    }

    public String getLocations() {
        return locations;
    }

    public void setLocations(String locations) {
        this.locations = locations;
    }

    public String getTable() {
        return table;
    }

    public void setTable(String table) {
        this.table = table;
    }

    public DataSource getDataSource() {
        return dataSource;
    }

    public void setDataSource(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void setLogger(Logger logger) {
        this.logger = logger;
    }
}
