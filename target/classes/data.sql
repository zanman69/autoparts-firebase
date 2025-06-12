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
