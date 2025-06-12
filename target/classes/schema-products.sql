-- Drop existing products table if it exists
DROP TABLE IF EXISTS products;

-- Create products table
CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    part_number VARCHAR(50) NOT NULL,
    product_name VARCHAR(255) NOT NULL,
    masterparts_pn VARCHAR(100),
    masterparts_cost DECIMAL(15,4) DEFAULT 0.0000,
    mpd_pn VARCHAR(100),
    mpd_cost DECIMAL(15,4) DEFAULT 0.0000,
    dover_pn VARCHAR(100),
    dover_cost DECIMAL(15,4) DEFAULT 0.0000,
    product_no VARCHAR(50),
    product_active BOOLEAN DEFAULT TRUE,
    product_category VARCHAR(100),
    qty_in_stock INT DEFAULT 0,
    unit_price DECIMAL(15,4) DEFAULT 0.0000,
    created_time DATETIME,
    modified_time DATETIME,
    UNIQUE KEY uk_part_number (part_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
