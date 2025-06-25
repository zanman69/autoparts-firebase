-- Drop all tables if they exist
SET FOREIGN_KEY_CHECKS = 0;

-- Drop tables in reverse order of dependency
DROP TABLE IF EXISTS backorders;
DROP TABLE IF EXISTS wp_zbs_contacts;

-- Reset foreign key checks
SET FOREIGN_KEY_CHECKS = 1;

-- Create wp_zbs_contacts table with all necessary columns
CREATE TABLE wp_zbs_contacts (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  customer_id BIGINT UNSIGNED DEFAULT NULL,
  -- Add other contact fields as needed
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create backorders table with foreign key
CREATE TABLE backorders (
  id BIGINT NOT NULL AUTO_INCREMENT,
  order_date DATE NOT NULL,
  customer_id BIGINT UNSIGNED NOT NULL,
  order_number VARCHAR(255) NOT NULL,
  status ENUM('PENDING','PROCESSING','FULFILLED','CANCELLED') NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY UK_r8cxv08w91jiayi397a8hsotl (order_number),
  CONSTRAINT FKl3h1sr1m8objcbd47fq2w0odi 
    FOREIGN KEY (customer_id) 
    REFERENCES wp_zbs_contacts (id)
    ON DELETE CASCADE
    ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
