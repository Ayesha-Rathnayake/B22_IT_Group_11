INSERT INTO users (username, full_name, email, password_hash, role, status, created_at)
SELECT 'otherclient', 'Other Client', 'other@example.test', password_hash, 'CLIENT', 'ACTIVE', UTC_TIMESTAMP()
FROM users WHERE username = 'user';
INSERT INTO sales (plant_id, customer_id, quantity, unit_price, total_price, sold_at)
SELECT 1, id, 1, 15.50, 15.50, UTC_TIMESTAMP() FROM users WHERE role = 'CLIENT';
