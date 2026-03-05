INSERT INTO products (id, name, stock_quantity, price)
VALUES
    ('P001', 'Mechanical Keyboard', 50, 299.99),
    ('P002', 'Wireless Mouse', 100, 89.99),
    ('P003', 'HD Monitor 24"', 30, 899.99),
    ('P004', 'USB-C Hub', 75, 149.99),
    ('P005', 'Laptop Stand', 60, 199.99)
ON CONFLICT (id) DO NOTHING;
