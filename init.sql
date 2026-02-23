CREATE TABLE IF NOT EXISTS suppliers (
    id BIGSERIAL PRIMARY KEY,
    cif VARCHAR(20) UNIQUE NOT NULL,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    internal_code VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS invoices (
    id BIGSERIAL PRIMARY KEY,
    invoice_number VARCHAR(50) UNIQUE NOT NULL,
    date DATE NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    supplier_id BIGINT NOT NULL,
    CONSTRAINT fk_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(id)
);

INSERT INTO suppliers (cif, name, email, internal_code) VALUES
('A12345678', 'Acme Corp', 'contact@acme.com', 'SUP-001'),
('B87654321', 'Tech Solutions', 'info@techsolutions.com', 'SUP-002'),
('C11223344', 'Global Imports', 'sales@globalimports.com', 'SUP-003')
ON CONFLICT (cif) DO NOTHING;

INSERT INTO invoices (invoice_number, date, amount, supplier_id) VALUES
('INV-2024-001', '2024-01-15', 1500.00, 1),
('INV-2024-002', '2024-02-20', 2300.50, 1),
('INV-2024-003', '2024-03-10', 850.25, 1),
('INV-2024-004', '2024-06-05', 4200.00, 1),
('INV-2024-005', '2024-01-08', 500.00, 2),
('INV-2024-006', '2024-04-12', 1750.75, 2),
('INV-2024-007', '2024-07-22', 3200.00, 2),
('INV-2024-008', '2024-02-28', 900.00, 3),
('INV-2024-009', '2024-05-15', 2100.50, 3);
