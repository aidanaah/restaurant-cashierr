CREATE TABLE IF NOT EXISTS dishes (
    id       SERIAL PRIMARY KEY,
    name     VARCHAR(100) NOT NULL,
    category VARCHAR(50)  NOT NULL,
    price    NUMERIC(10, 2) NOT NULL CHECK (price >= 0)
);

CREATE TABLE IF NOT EXISTS restaurant_tables (
    id           SERIAL PRIMARY KEY,
    table_number INT NOT NULL UNIQUE,
    seats        INT NOT NULL CHECK (seats > 0)
);

CREATE TABLE IF NOT EXISTS orders (
    id         SERIAL PRIMARY KEY,
    table_id   INT NOT NULL REFERENCES restaurant_tables (id) ON DELETE CASCADE,
    dish_id    INT NOT NULL REFERENCES dishes (id) ON DELETE RESTRICT,
    quantity   INT NOT NULL CHECK (quantity > 0),
    status     VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

INSERT INTO dishes (name, category, price)
SELECT * FROM (VALUES
    ('Борщ', 'Супы', 1800.00),
    ('Бешбармак', 'Горячее', 4500.00),
    ('Цезарь', 'Салаты', 3200.00),
    ('Чай', 'Напитки', 600.00),
    ('Лимонад', 'Напитки', 1200.00)
) AS v(name, category, price)
WHERE NOT EXISTS (SELECT 1 FROM dishes);

INSERT INTO restaurant_tables (table_number, seats)
SELECT * FROM (VALUES (1, 2), (2, 4), (3, 6)) AS v(table_number, seats)
WHERE NOT EXISTS (SELECT 1 FROM restaurant_tables)
