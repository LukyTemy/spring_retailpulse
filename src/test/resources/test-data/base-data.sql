INSERT INTO users (username, email, password_hash, role) VALUES ('admin-test', 'admin-test@example.com', 'hash', 'SUPERADMIN');
INSERT INTO users (username, email, password_hash, role) VALUES ('officer-test', 'officer-test@example.com', 'hash', 'OFFICER');

INSERT INTO customer (customer_id, age, gender, region) VALUES ('C1', 30, 'Female', 'Central');
INSERT INTO customer (customer_id, age, gender, region) VALUES ('C2', 45, 'Male', 'East');

INSERT INTO product (product_id, category) VALUES ('P1', 'Electronics');
INSERT INTO product (product_id, category) VALUES ('P2', 'Home');

INSERT INTO ecommerce_order (
    order_id, customer_id, product_id, price, discount, quantity, payment_method, order_date,
    delivery_time_days, returned, total_amount, shipping_cost, profit_margin
) VALUES ('O1', 'C1', 'P1', 100.00, 10.00, 2, 'Card', '2026-01-01', 3, 'No', 180.00, 12.00, 20.00);

INSERT INTO ecommerce_order (
    order_id, customer_id, product_id, price, discount, quantity, payment_method, order_date,
    delivery_time_days, returned, total_amount, shipping_cost, profit_margin
) VALUES ('O2', 'C2', 'P2', 50.00, 0.00, 1, 'Cash', '2026-01-02', 5, 'Yes', 50.00, 8.00, 12.00);

INSERT INTO order_items (order_id, product_id, quantity, discount_applied, total_amount)
VALUES ('O1', 'P1', 2, 10.00, 180.00);

INSERT INTO shipping_details (order_id, shipping_cost, delivery_time_days, returned)
VALUES ('O1', 12.00, 3, 'No');
