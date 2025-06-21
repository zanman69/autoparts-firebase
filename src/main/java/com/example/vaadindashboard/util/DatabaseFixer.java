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
            // Check if the foreign key exists
            boolean fkExists = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) > 0 FROM information_schema.TABLE_CONSTRAINTS " +
                "WHERE CONSTRAINT_SCHEMA = DATABASE() " +
                "AND TABLE_NAME = 'backorders' " +
                "AND CONSTRAINT_NAME = 'FKl3h1sr1m8objcbd47fq2w0odi' " +
                "AND CONSTRAINT_TYPE = 'FOREIGN KEY'", Boolean.class);

            // Disable foreign key checks
            jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS=0");
            
            // Drop the foreign key constraint if it exists
            if (fkExists) {
                jdbcTemplate.execute("""
                    ALTER TABLE `backorders` 
                    DROP FOREIGN KEY `FKl3h1sr1m8objcbd47fq2w0odi`
                    """);
                System.out.println("Dropped existing foreign key constraint");
            } else {
                System.out.println("Foreign key constraint does not exist, skipping drop");
            }
            
            // Check if auto_increment needs to be added
            boolean needsAutoIncrement = !jdbcTemplate.queryForObject(
                "SELECT EXTRA = 'auto_increment' FROM information_schema.COLUMNS " +
                "WHERE TABLE_SCHEMA = DATABASE() " +
                "AND TABLE_NAME = 'wp_zbs_contacts' " +
                "AND COLUMN_NAME = 'id'", Boolean.class);

            if (needsAutoIncrement) {
                // Modify the column to add AUTO_INCREMENT
                jdbcTemplate.execute("""
                    ALTER TABLE `wp_zbs_contacts` 
                    MODIFY COLUMN `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT
                    """);
                System.out.println("Added AUTO_INCREMENT to wp_zbs_contacts.id");
            } else {
                System.out.println("AUTO_INCREMENT already exists on wp_zbs_contacts.id");
            }
            
            // Recreate the foreign key constraint if it was dropped
            if (fkExists) {
                jdbcTemplate.execute("""
                    ALTER TABLE `backorders` 
                    ADD CONSTRAINT `FKl3h1sr1m8objcbd47fq2w0odi` 
                    FOREIGN KEY (`customer_id`) REFERENCES `wp_zbs_contacts` (`id`)
                    """);
                System.out.println("Recreated foreign key constraint");
            }
            
            // Re-enable foreign key checks
            jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS=1");
            
            System.out.println("Database schema check/update completed successfully");
        } catch (Exception e) {
            System.err.println("Error during database schema update: " + e.getMessage());
            throw e;
        }
    }
}
