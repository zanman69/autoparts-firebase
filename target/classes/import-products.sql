-- Insert sample products if the table is empty
INSERT INTO products (
    part_number, 
    product_name, 
    masterparts_pn, 
    mpd_pn, 
    dover_pn, 
    product_no, 
    product_active, 
    product_category, 
    qty_in_stock, 
    unit_price, 
    created_time, 
    modified_time
)
SELECT * FROM (
    SELECT 
        'P1001', 
        'Brake Pad Set', 
        'MP-1001', 
        'MPD-1001', 
        'DOV-1001', 
        'BP1001', 
        TRUE, 
        'Brakes', 
        25, 
        59.99, 
        CURRENT_TIMESTAMP, 
        CURRENT_TIMESTAMP
    UNION SELECT 'P1002', 'Oil Filter', 'MP-1002', 'MPD-1002', 'DOV-1002', 'OF1002', TRUE, 'Filters', 50, 12.99, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
    UNION SELECT 'P1003', 'Air Filter', 'MP-1003', 'MPD-1003', 'DOV-1003', 'AF1003', TRUE, 'Filters', 30, 24.99, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
    UNION SELECT 'P1004', 'Spark Plug Set', 'MP-1004', 'MPD-1004', 'DOV-1004', 'SP1004', TRUE, 'Ignition', 40, 39.99, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
    UNION SELECT 'P1005', 'Wiper Blade', 'MP-1005', 'MPD-1005', 'DOV-1005', 'WB1005', TRUE, 'Exterior', 35, 19.99, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM products);
