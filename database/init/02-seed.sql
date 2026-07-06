USE techmart_db;

INSERT INTO products (name, description, price, available_quantity, reorder_level, active, version)
VALUES
    ('Wireless Keyboard', 'Compact keyboard with multi-device Bluetooth pairing.', 59.99, 120, 20, TRUE, 0),
    ('Noise Cancelling Headphones', 'Over-ear headphones with active noise cancellation.', 149.50, 80, 15, TRUE, 0),
    ('USB-C Docking Station', 'Docking station with HDMI, Ethernet, and USB expansion.', 89.00, 45, 10, TRUE, 0),
    ('Smart Fitness Watch', 'Water-resistant wearable with heart-rate tracking.', 129.99, 35, 8, TRUE, 0),
    ('Portable SSD 1TB', 'High-speed USB-C portable storage drive.', 109.95, 60, 12, TRUE, 0);
