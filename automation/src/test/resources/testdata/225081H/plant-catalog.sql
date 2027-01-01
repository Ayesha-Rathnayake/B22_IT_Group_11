-- Use only in a fresh test schema after the training app has run its migrations.
-- Keep the IDs stable for the public details endpoints and price tie-breaker.
START TRANSACTION;
INSERT INTO categories (id, name, parent_id, created_at) VALUES
    (1, 'Indoor',     NULL, UTC_TIMESTAMP()),
    (2, 'Succulents',    1, UTC_TIMESTAMP()),
    (3, 'Ferns',         1, UTC_TIMESTAMP()),
    (4, 'Outdoor',    NULL, UTC_TIMESTAMP()),
    (5, 'Flowers',       4, UTC_TIMESTAMP());

INSERT INTO plants (id, name, category_id, price, quantity, created_at) VALUES
    ( 1, 'Aloe Vera',       2, 15.50, 10, UTC_TIMESTAMP()),
    ( 2, 'Fiddle Leaf Fig', 3, 20.00,  3, UTC_TIMESTAMP()),
    ( 3, 'Bonsai Tree',     2, 45.99,  0, UTC_TIMESTAMP()),
    ( 4, 'Cactus',          2,  6.50,  7, UTC_TIMESTAMP()),
    ( 5, 'Spider Plant',    3, 20.00,  8, UTC_TIMESTAMP()),
    ( 6, 'Peace Lily',      5, 21.00,  8, UTC_TIMESTAMP()),
    ( 7, 'Jade Plant',      2, 14.00,  6, UTC_TIMESTAMP()),
    ( 8, 'Monstera',        3, 35.00, 12, UTC_TIMESTAMP()),
    ( 9, 'Lavender',        5, 12.00,  9, UTC_TIMESTAMP()),
    (10, 'Orchid',          5, 50.00,  6, UTC_TIMESTAMP()),
    (11, 'Rose Bush',       5, 22.00,  5, UTC_TIMESTAMP()),
    (12, 'Rubber Plant',    3, 30.00,  8, UTC_TIMESTAMP()),
    (13, 'Snake Plant',     2, 18.00,  5, UTC_TIMESTAMP()),
    (14, 'Boston Fern',     3, 17.00,  7, UTC_TIMESTAMP()),
    (15, 'Maidenhair Fern', 3, 19.00,  8, UTC_TIMESTAMP());
COMMIT;
