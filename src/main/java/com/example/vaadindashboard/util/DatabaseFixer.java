package com.example.vaadindashboard.util;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;

@Component
public class DatabaseFixer {
    
    private final JdbcTemplate jdbcTemplate;

    public DatabaseFixer(DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    @Transactional
    public void fixAutoIncrement() {
        try {
            // Clean up Flyway schema history
            cleanFlywaySchemaHistory();
            
            // Disable foreign key checks
            jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS=0");
            
            try {
                // Check if the foreign key exists before trying to drop it
                boolean fkExists = jdbcTemplate.queryForObject("""
                    SELECT COUNT(*) > 0 
                    FROM information_schema.TABLE_CONSTRAINTS 
                    WHERE CONSTRAINT_SCHEMA = DATABASE() 
                    AND TABLE_NAME = 'backorders' 
                    AND CONSTRAINT_NAME = 'FKl3h1sr1m8objcbd47fq2w0odi'
                    AND CONSTRAINT_TYPE = 'FOREIGN KEY'
                    """, Boolean.class);

                if (fkExists) {
                    // Drop the foreign key constraint
                    jdbcTemplate.execute("""
                        ALTER TABLE `backorders` 
                        DROP FOREIGN KEY `FKl3h1sr1m8objcbd47fq2w0odi`
                        """);
                }
                
                // Modify the column to add AUTO_INCREMENT
                jdbcTemplate.execute("""
                    ALTER TABLE `wp_zbs_contacts` 
                    MODIFY COLUMN `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT
                    """);
                
                // Log column types for debugging
                String backordersType = jdbcTemplate.queryForObject(
                    "SELECT DATA_TYPE FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = 'backorders' AND COLUMN_NAME = 'customer_id' AND TABLE_SCHEMA = DATABASE()",
                    String.class);
                String contactsType = jdbcTemplate.queryForObject(
                    "SELECT DATA_TYPE, COLUMN_TYPE FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = 'wp_zbs_contacts' AND COLUMN_NAME = 'id' AND TABLE_SCHEMA = DATABASE()",
                    (rs, rowNum) -> rs.getString("DATA_TYPE") + " " + rs.getString("COLUMN_TYPE"));
                
                System.out.println("Column types - backorders.customer_id: " + backordersType);
                System.out.println("Column types - wp_zbs_contacts.id: " + contactsType);
                
                // Only add the constraint if it doesn't exist
                if (!fkExists) {
                    try {
                        // First ensure the columns are compatible
                        jdbcTemplate.execute("""
                            ALTER TABLE `backorders`
                            MODIFY COLUMN `customer_id` BIGINT UNSIGNED NOT NULL
                            """);
                            
                        System.out.println("Successfully modified backorders.customer_id to BIGINT UNSIGNED");
                        
                        // Now add the constraint
                        jdbcTemplate.execute("""
                            ALTER TABLE `backorders` 
                            ADD CONSTRAINT `FKl3h1sr1m8objcbd47fq2w0odi` 
                            FOREIGN KEY (`customer_id`) REFERENCES `wp_zbs_contacts` (`id`)
                            """);
                            
                        System.out.println("Successfully added foreign key constraint");
                    } catch (Exception e) {
                        System.err.println("Error adding foreign key: " + e.getMessage());
                        throw e;
                    }
                }
                
                System.out.println("Successfully fixed auto-increment for wp_zbs_contacts.id");
            } finally {
                // Always re-enable foreign key checks
                jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS=1");
            }
        } catch (Exception e) {
            System.err.println("Error fixing auto-increment: " + e.getMessage());
            throw e;
        }
    }
    
    @Transactional
    public void cleanFlywaySchemaHistory() {
        try {
            // Check if flyway_schema_history table exists
            boolean tableExists = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) > 0 FROM information_schema.tables " +
                "WHERE table_schema = DATABASE() AND table_name = 'flyway_schema_history'", 
                Boolean.class);
                
            if (tableExists) {
                // Remove failed migration records
                int deleted = jdbcTemplate.update(
                    "DELETE FROM flyway_schema_history WHERE success = 0 OR success IS NULL");
                
                // If we have a failed V2 migration, also remove the success record to force re-application
                jdbcTemplate.update(
                    "DELETE FROM flyway_schema_history WHERE version = '2'");
                
                System.out.println("Cleaned up Flyway schema history. Removed " + deleted + " failed migrations.");
                
                // Reset the sequence if needed (for H2, MySQL doesn't need this)
                try {
                    jdbcTemplate.update("ALTER TABLE flyway_schema_history ALTER COLUMN installed_rank RESTART WITH 1");
                } catch (Exception e) {
                    // Ignore if not supported (e.g., MySQL)
                }
            } else {
                System.out.println("Flyway schema history table does not exist, skipping cleanup");
            }
        } catch (Exception e) {
            System.err.println("Error cleaning Flyway schema history: " + e.getMessage());
            throw e;
        }
    }
}
