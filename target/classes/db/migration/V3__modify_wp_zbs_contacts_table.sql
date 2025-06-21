-- Disable foreign key checks temporarily
SET FOREIGN_KEY_CHECKS = 0;

-- Create a temporary table to store the foreign key constraint information
CREATE TEMPORARY TABLE temp_fk_info AS
SELECT 
    TABLE_NAME, 
    COLUMN_NAME, 
    CONSTRAINT_NAME, 
    REFERENCED_TABLE_NAME, 
    REFERENCED_COLUMN_NAME
FROM 
    INFORMATION_SCHEMA.KEY_COLUMN_USAGE
WHERE 
    REFERENCED_TABLE_NAME = 'wp_zbs_contacts' 
    AND REFERENCED_COLUMN_NAME = 'ID';

-- Drop the foreign key constraint if it exists
SET @sql = NULL;
SELECT 
    GROUP_CONCAT(
        CONCAT(
            'ALTER TABLE `',
            TABLE_NAME,
            '` DROP FOREIGN KEY `',
            CONSTRAINT_NAME,
            '`;'
        )
    ) INTO @sql
FROM 
    temp_fk_info;

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Modify the ID column to be auto-increment
ALTER TABLE wp_zbs_contacts 
MODIFY COLUMN ID BIGINT UNSIGNED NOT NULL AUTO_INCREMENT;

-- Recreate the foreign key constraints
SET @sql = NULL;
SELECT 
    GROUP_CONCAT(
        CONCAT(
            'ALTER TABLE `',
            TABLE_NAME,
            '` ADD CONSTRAINT `',
            CONSTRAINT_NAME,
            '` FOREIGN KEY (`',
            COLUMN_NAME,
            '`) REFERENCES `',
            REFERENCED_TABLE_NAME,
            '`(`',
            REFERENCED_COLUMN_NAME,
            '`) ON DELETE RESTRICT ON UPDATE CASCADE;'
        )
    ) INTO @sql
FROM 
    temp_fk_info;

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Clean up
DROP TEMPORARY TABLE IF EXISTS temp_fk_info;

-- Re-enable foreign key checks
SET FOREIGN_KEY_CHECKS = 1;
