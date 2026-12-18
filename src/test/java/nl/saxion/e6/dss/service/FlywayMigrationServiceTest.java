package nl.saxion.e6.dss.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import javax.sql.DataSource;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class FlywayMigrationServiceTest {

    @Mock
    private Logger logger;

    @Mock
    private DataSource dataSource;

    private FlywayMigrationService migrationService;

    @BeforeEach
    void setUp() {
        migrationService = new FlywayMigrationService();
        migrationService.setLogger(logger);
        migrationService.setEnabled(true);
        migrationService.setBaselineOnMigrate(true);
        migrationService.setBaselineVersion("001");
        migrationService.setLocations("classpath:db/migration");
        migrationService.setTable("flyway_schema_history");
    }

    @Test
    @DisplayName("Default configuration properties should have expected values")
    void testDefaultConfigurationValues() {
        FlywayMigrationService defaultService = new FlywayMigrationService();
        assertTrue(defaultService.isEnabled());
        assertTrue(defaultService.isBaselineOnMigrate());
        assertEquals("001", defaultService.getBaselineVersion());
        assertEquals("classpath:db/migration", defaultService.getLocations());
        assertEquals("flyway_schema_history", defaultService.getTable());
    }

    @Test
    @DisplayName("init should do nothing and log when disabled")
    void testInit_WhenDisabled() {
        migrationService.setEnabled(false);
        migrationService.setDataSource(dataSource);

        migrationService.init();

        verify(logger).info(contains("disabled via configuration"));
    }

    @Test
    @DisplayName("init should do nothing and log warning when dataSource is null")
    void testInit_WhenDataSourceNull() {
        migrationService.setDataSource(null);

        migrationService.init();

        verify(logger).warn(contains("DataSource java:jboss/datasources/DSS is not available"));
    }

    @Test
    @DisplayName("migrate should fail gracefully with IllegalStateException when connection fails")
    void testMigrate_ThrowsExceptionOnFailure() {
        migrationService.setDataSource(dataSource);

        assertThrows(IllegalStateException.class, () -> migrationService.migrate());
        verify(logger).error(contains("Flyway database migration failed"), any(Throwable.class));
    }

    @Test
    @DisplayName("Flyway migration scripts should exist on classpath in db/migration")
    void testMigrationScriptsExistOnClasspath() {
        ClassLoader cl = getClass().getClassLoader();
        InputStream v000Stream = cl.getResourceAsStream("db/migration/V000__Baseline-DSS-Schema.sql");
        assertNotNull(v000Stream, "V000__Baseline-DSS-Schema.sql must be present on the classpath in db/migration");

        InputStream v001Stream = cl.getResourceAsStream("db/migration/V001__DSS-Seed-device-types.sql");
        assertNotNull(v001Stream, "V001__DSS-Seed-device-types.sql must be present on the classpath in db/migration");
    }
}
