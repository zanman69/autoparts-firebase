-- Insert sample parts if the table is empty
INSERT INTO parts (part_number, name, description, category, price, quantity_in_stock, active)
SELECT * FROM (
    SELECT 'P1001', 'Brake Pad Set', 'Front brake pads for compact cars', 'Brakes', 59.99, 25, TRUE
    UNION SELECT 'P1002', 'Oil Filter', 'High-performance oil filter', 'Filters', 12.99, 50, TRUE
    UNION SELECT 'P1003', 'Air Filter', 'Premium air filter for better airflow', 'Filters', 24.99, 30, TRUE
    UNION SELECT 'P1004', 'Spark Plug Set', 'Iridium spark plugs (set of 4)', 'Ignition', 39.99, 40, TRUE
    UNION SELECT 'P1005', 'Wiper Blade', 'All-weather wiper blade (pair)', 'Exterior', 19.99, 35, TRUE
    UNION SELECT 'P1006', 'Brake Pad Set V2', 'Improved front brake pads with longer life', 'Brakes', 64.99, 15, TRUE
    UNION SELECT 'P1007', 'Oil Filter Pro', 'Premium oil filter with extended life', 'Filters', 15.99, 30, TRUE
    UNION SELECT 'P1008', 'Air Filter MAX', 'High-flow performance air filter', 'Filters', 29.99, 20, TRUE
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM parts);

-- Insert sample part supersessions
INSERT INTO part_supersessions (part_id, superseded_part_id, reason, effective_date)
SELECT * FROM (
    -- P1006 (new brake pads) supersedes P1001 (old brake pads)
    SELECT 
        (SELECT id FROM parts WHERE part_number = 'P1006') as part_id,
        (SELECT id FROM parts WHERE part_number = 'P1001') as superseded_part_id,
        'Improved compound for longer life and better performance' as reason,
        '2025-01-01' as effective_date
    
    UNION ALL
    
    -- P1007 (new oil filter) supersedes P1002 (old oil filter)
    SELECT 
        (SELECT id FROM parts WHERE part_number = 'P1007'),
        (SELECT id FROM parts WHERE part_number = 'P1002'),
        'New design with improved filtration and longer service life',
        '2025-03-15'
    
    UNION ALL
    
    -- P1008 (new air filter) supersedes P1003 (old air filter)
    SELECT 
        (SELECT id FROM parts WHERE part_number = 'P1008'),
        (SELECT id FROM parts WHERE part_number = 'P1003'),
        'High-flow design for better engine performance',
        '2025-02-01'
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM part_supersessions);

-- Insert sample suppliers
INSERT INTO suppliers (name, contact_person, email, phone, address, city, state, postal_code, country, tax_id, payment_terms, active)
SELECT * FROM (
    SELECT 'AutoParts Direct', 'John Smith', 'john.smith@autopartsdirect.com', '+1-800-555-0101', '1234 Industrial Way', 'Detroit', 'Michigan', '48201', 'USA', '12-3456789', 'Net 30', TRUE
    UNION ALL SELECT 'Global Auto Components', 'Maria Garcia', 'mgarcia@globalautocomp.com', '+1-213-555-0123', '789 Commerce St', 'Los Angeles', 'California', '90015', 'USA', '98-7654321', 'Net 45', TRUE
    UNION ALL SELECT 'Euro Auto Imports', 'Hans Mueller', 'h.mueller@euroautoimports.de', '+49 30 1234567', 'Hauptstraße 10', 'Berlin', 'Berlin', '10115', 'Germany', 'DE123456789', 'Net 60', TRUE
    UNION ALL SELECT 'Asian Auto Parts Co', 'Wei Chen', 'w.chen@asianautoparts.cn', '+86 10 8765 4321', '88 Jianguo Road', 'Beijing', 'Beijing', '100022', 'China', 'CHN123456789', '50% Advance, 50% on delivery', TRUE
    UNION ALL SELECT 'Pro Auto Supply', 'Robert Johnson', 'rjohnson@proautosupply.com', '+1-312-555-0198', '456 Auto Mall Blvd', 'Chicago', 'Illinois', '60601', 'USA', '45-6789123', 'Net 30', TRUE
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM suppliers);

-- Insert supplier parts
INSERT INTO supplier_parts (supplier_id, part_id, supplier_part_number, supplier_price, currency, lead_time_days, minimum_order_quantity, packaging_details, notes, active)
SELECT * FROM (
    -- AutoParts Direct parts
    SELECT 
        (SELECT id FROM suppliers WHERE name = 'AutoParts Direct') as supplier_id,
        (SELECT id FROM parts WHERE part_number = 'P1006') as part_id,
        'APD-BP-2025' as supplier_part_number,
        45.00 as supplier_price,
        'USD' as currency,
        5 as lead_time_days,
        2 as minimum_order_quantity,
        'Box of 2 sets' as packaging_details,
        'New improved compound' as notes,
        TRUE as active
    
    UNION ALL
    
    -- Global Auto Components parts
    SELECT 
        (SELECT id FROM suppliers WHERE name = 'Global Auto Components') as supplier_id,
        (SELECT id FROM parts WHERE part_number = 'P1007') as part_id,
        'GAC-OF-PRO' as supplier_part_number,
        10.50 as supplier_price,
        'USD' as currency,
        7 as lead_time_days,
        10 as minimum_order_quantity,
        'Case of 10' as packaging_details,
        'Premium quality' as notes,
        TRUE as active
    
    UNION ALL
    
    -- Euro Auto Imports parts
    SELECT 
        (SELECT id FROM suppliers WHERE name = 'Euro Auto Imports') as supplier_id,
        (SELECT id FROM parts WHERE part_number = 'P1008') as part_id,
        'EAI-AF-PERF' as supplier_part_number,
        22.50 as supplier_price,
        'EUR' as currency,
        10 as lead_time_days,
        5 as minimum_order_quantity,
        'Box of 5' as packaging_details,
        'High performance' as notes,
        TRUE as active
    
    UNION ALL
    
    -- Asian Auto Parts Co parts
    SELECT 
        (SELECT id FROM suppliers WHERE name = 'Asian Auto Parts Co') as supplier_id,
        (SELECT id FROM parts WHERE part_number = 'P1004') as part_id,
        'AAP-SP-4PK' as supplier_part_number,
        28.00 as supplier_price,
        'USD' as currency,
        14 as lead_time_days,
        20 as minimum_order_quantity,
        'Set of 4' as packaging_details,
        'Iridium tip' as notes,
        TRUE as active
    
    UNION ALL
    
    -- Pro Auto Supply parts
    SELECT 
        (SELECT id FROM suppliers WHERE name = 'Pro Auto Supply') as supplier_id,
        (SELECT id FROM parts WHERE part_number = 'P1005') as part_id,
        'PAS-WB-22' as supplier_part_number,
        14.50 as supplier_price,
        'USD' as currency,
        3 as lead_time_days,
        5 as minimum_order_quantity,
        'Pair' as packaging_details,
        'All-weather' as notes,
        TRUE as active
    
    -- Add more supplier parts as needed
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM supplier_parts);
