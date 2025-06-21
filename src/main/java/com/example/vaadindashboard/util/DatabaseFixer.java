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
            // Disable foreign key checks
            jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS=0");
            
            // Drop the foreign key constraint
            jdbcTemplate.execute("""
                ALTER TABLE `backorders` 
                DROP FOREIGN KEY `FKl3h1sr1m8objcbd47fq2w0odi`
                """);
            
            // Modify the column to add AUTO_INCREMENT
            jdbcTemplate.execute("""
                ALTER TABLE `wp_zbs_contacts` 
                MODIFY COLUMN `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT
                """);
            
            // Recreate the foreign key constraint
            jdbcTemplate.execute("""
                ALTER TABLE `backorders` 
                ADD CONSTRAINT `FKl3h1sr1m8objcbd47fq2w0odi` 
                FOREIGN KEY (`customer_id`) REFERENCES `wp_zbs_contacts` (`id`)
                """);
            
            // Re-enable foreign key checks
            jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS=1");
            
            System.out.println("Successfully fixed auto-increment for wp_zbs_contacts.id");
        } catch (Exception e) {
            System.err.println("Error fixing auto-increment: " + e.getMessage());
            throw e;
        }
    }
}
