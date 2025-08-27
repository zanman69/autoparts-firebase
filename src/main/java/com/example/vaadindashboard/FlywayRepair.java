package com.example.vaadindashboard;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.output.RepairResult;
import org.flywaydb.core.api.output.MigrateResult;
import org.flywaydb.core.api.MigrationInfo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.core.annotation.Order;
import org.springframework.beans.factory.annotation.Value;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
@Order(1) // Ensures this runs before other CommandLineRunners
public class FlywayRepair implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(FlywayRepair.class);

    @Autowired
    private DataSource dataSource;

    @Value("${flyway.repair.enabled:false}")
    private boolean repairEnabled;

    @Value("${flyway.locations:classpath:db/migration}")
    private String[] locations;

    @Override
    public void run(String... args) throws Exception {
        if (!repairEnabled) {
            logger.info("Flyway repair is disabled. Set flyway.repair.enabled=true to enable.");
            return;
        }

        logger.info("=== Starting Flyway Repair ===");
        
        try {
            // Configure Flyway
            Flyway flyway = Flyway.configure()
                    .dataSource(dataSource)
                    .locations(locations)
                    .baselineOnMigrate(true)
                    .validateOnMigrate(false) // Disable validation before repair
                    .cleanDisabled(true) // Prevent accidental clean operations
                    .load();

            // Show current state before repair
            logger.info("Database state before repair:");
            showMigrationInfo(flyway);

            // Perform repair
            RepairResult repairResult = flyway.repair();
            logger.info("Flyway repair completed successfully!");
            logger.info("Repairs made: {}", repairResult.repairActions.size());
            
            if (!repairResult.repairActions.isEmpty()) {
                repairResult.repairActions.forEach(action -> 
                    logger.info("Repair action: {}", action));
            }

            // Show state after repair
            logger.info("Database state after repair:");
            showMigrationInfo(flyway);
                    
            // Run migrations
            logger.info("Running migrations...");
            MigrateResult migrateResult = flyway.migrate();
            logger.info("Migration completed. Migrations executed: {}", 
                migrateResult.migrationsExecuted);
            
            // Show final state
            logger.info("Final database state:");
            showMigrationInfo(flyway);
            
        } catch (Exception e) {
            logger.error("Error during Flyway repair and migration:", e);
            throw e; // Re-throw to stop application startup on failure
        }
    }

    private void showMigrationInfo(Flyway flyway) {
        try {
            MigrationInfo[] migrations = flyway.info().all();
            for (MigrationInfo migration : migrations) {
                logger.info("Version: {}, Description: {}, State: {}, Installed: {}", 
                    migration.getVersion() != null ? migration.getVersion() : "N/A",
                    migration.getDescription(), 
                    migration.getState(),
                    migration.getInstalledOn() != null ? migration.getInstalledOn() : "N/A");
            }
        } catch (Exception e) {
            logger.warn("Could not retrieve migration info: {}", e.getMessage());
        }
    }
}