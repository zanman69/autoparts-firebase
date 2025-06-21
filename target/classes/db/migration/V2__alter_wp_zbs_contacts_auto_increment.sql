-- Drop the foreign key constraint first
SET FOREIGN_KEY_CHECKS=0;

-- Add auto-increment to wp_zbs_contacts.id
ALTER TABLE wp_zbs_contacts MODIFY COLUMN ID BIGINT UNSIGNED NOT NULL AUTO_INCREMENT;

-- Re-enable foreign key checks
SET FOREIGN_KEY_CHECKS=1;
