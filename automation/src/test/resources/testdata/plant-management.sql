-- The admin tests require subcategory 4 and a sold plant with ID 14.
UPDATE categories SET name = 'Succulent', parent_id = 1 WHERE id = 4;
INSERT INTO categories (id, name, parent_id, created_at) VALUES (6, 'Outdoor', NULL, UTC_TIMESTAMP());
UPDATE categories SET parent_id = 6 WHERE id = 5;
UPDATE plants SET name = 'Sold Plant' WHERE id = 14;
INSERT INTO sales (plant_id, customer_id, quantity, unit_price, total_price, sold_at)
VALUES (14, NULL, 1, 17, 17, UTC_TIMESTAMP());

-- Both pagination tests need more than two ten-row pages.
INSERT INTO plants (id, name, category_id, price, quantity, created_at) VALUES
    (16, 'Agave', 4, 13.50, 8, UTC_TIMESTAMP()),
    (17, 'Haworthia', 4, 17.50, 5, UTC_TIMESTAMP()),
    (18, 'Marigold', 5, 12.50, 7, UTC_TIMESTAMP()),
    (19, 'Gardenia', 5, 18.00, 9, UTC_TIMESTAMP()),
    (20, 'Peony', 5, 24.50, 6, UTC_TIMESTAMP()),
    (21, 'Dahlia', 5, 22.50, 4, UTC_TIMESTAMP()),
    (22, 'Zinnia', 5, 11.50, 3, UTC_TIMESTAMP());
