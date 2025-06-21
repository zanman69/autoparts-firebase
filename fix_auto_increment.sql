-- Disable foreign key checks
SET FOREIGN_KEY_CHECKS=0;

-- Drop the foreign key constraint
ALTER TABLE `backorders` DROP FOREIGN KEY `FKl3h1sr1m8objcbd47fq2w0odi`;

-- Modify the column to add AUTO_INCREMENT
ALTER TABLE `wp_zbs_contacts` 
    MODIFY COLUMN `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT;

-- Recreate the foreign key constraint
ALTER TABLE `backorders` 
    ADD CONSTRAINT `FKl3h1sr1m8objcbd47fq2w0odi` 
    FOREIGN KEY (`customer_id`) REFERENCES `wp_zbs_contacts` (`id`);

-- Re-enable foreign key checks
SET FOREIGN_KEY_CHECKS=1;
