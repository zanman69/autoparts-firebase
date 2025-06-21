-- Ensure wp_zbs_contacts table has the correct structure
SET FOREIGN_KEY_CHECKS = 0;

-- Drop table if it exists to avoid conflicts
DROP TABLE IF EXISTS wp_zbs_contacts;

-- Recreate the table with proper structure
CREATE TABLE wp_zbs_contacts (
    ID BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    zbsc_email VARCHAR(255) NOT NULL,
    zbsc_fname VARCHAR(100),
    zbsc_lname VARCHAR(100),
    zbsc_mobtel VARCHAR(50),
    PRIMARY KEY (ID),
    UNIQUE KEY uk_zbsc_email (zbsc_email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Re-enable foreign key checks
SET FOREIGN_KEY_CHECKS = 1;
