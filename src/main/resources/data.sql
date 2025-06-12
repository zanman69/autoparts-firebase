-- Insert sample parts if the table is empty
INSERT INTO parts (part_number, name, description, category, price, quantity_in_stock, active)
SELECT * FROM (
    SELECT 'P1001', 'Brake Pad Set', 'Front brake pads for compact cars', 'Brakes', 59.99, 25, TRUE
    UNION SELECT 'P1002', 'Oil Filter', 'High-performance oil filter', 'Filters', 12.99, 50, TRUE
    UNION SELECT 'P1003', 'Air Filter', 'Premium air filter for better airflow', 'Filters', 24.99, 30, TRUE
    UNION SELECT 'P1004', 'Spark Plug Set', 'Iridium spark plugs (set of 4)', 'Ignition', 39.99, 40, TRUE
    UNION SELECT 'P1005', 'Wiper Blade', 'All-weather wiper blade (pair)', 'Exterior', 19.99, 35, TRUE
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM parts);
