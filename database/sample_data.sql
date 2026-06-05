USE myinventory_db;

-- Default admin: username admin / password admin123
INSERT INTO users (full_name, username, email, password_hash, role) VALUES
('Maria Santos', 'admin', 'admin@stockflow.local', '$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Admin'),
('Juan Dela Cruz', 'juan', 'juan@stockflow.local', '$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Staff');

INSERT INTO suppliers (supplier_name, contact_name, supplier_contact, phone, email) VALUES
('Metro Office Supplies', 'Rosa Mendoza', 'rosa@metrooffice.ph', '09171234567', 'sales@metrooffice.ph'),
('TechParts Philippines', 'Mark Reyes', 'mark@techparts.ph', '09189876543', 'orders@techparts.ph');

INSERT INTO inventory_items (sku, item_name, category, quantity, unit, reorder_level, unit_cost, supplier_id, storage_location) VALUES
('SKU-001', 'A4 Bond Paper (ream)', 'Office Supplies', 48, 'ream', 20, 185.00, 1, 'Shelf A1'),
('SKU-002', 'Ballpoint Pen (box)', 'Office Supplies', 12, 'box', 15, 120.00, 1, 'Shelf A2'),
('SKU-003', 'Wireless Mouse', 'Electronics', 8, 'pcs', 10, 450.00, 2, 'Shelf B1'),
('SKU-004', 'USB-C Cable 1m', 'Electronics', 3, 'pcs', 10, 199.00, 2, 'Shelf B2'),
('SKU-005', 'Hand Sanitizer 500ml', 'Hygiene', 0, 'bottle', 12, 89.00, 1, 'Shelf C1');

INSERT INTO stock_movements (item_id, item_name, movement_type, quantity, performed_by, notes) VALUES
(1, 'A4 Bond Paper (ream)', 'IN', 50, 'Maria Santos', 'Initial stock'),
(3, 'Wireless Mouse', 'IN', 10, 'Juan Dela Cruz', 'Delivery from TechParts'),
(3, 'Wireless Mouse', 'OUT', 2, 'Juan Dela Cruz', 'Issued to HR dept'),
(5, 'Hand Sanitizer 500ml', 'OUT', 5, 'Maria Santos', 'Restroom supply');

INSERT INTO sync_log (message) VALUES ('Database initialized with sample inventory data');
