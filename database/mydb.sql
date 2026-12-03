CREATE DATABASE IF NOT EXISTS mydb
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE mydb;

-- Drop child tables first to allow clean re-runs
DROP TABLE IF EXISTS order_item;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS product;
DROP TABLE IF EXISTS grind_option;
DROP TABLE IF EXISTS bag_size;
DROP TABLE IF EXISTS category;
DROP TABLE IF EXISTS users;


-- 1. Users (customers and the one admin; the role column tells them apart)
CREATE TABLE users (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(150) NOT NULL UNIQUE,
    phone       VARCHAR(20)  NOT NULL,
    address     VARCHAR(255) NOT NULL,
    password    VARCHAR(72)  NOT NULL,
    role        VARCHAR(20)  NOT NULL DEFAULT 'CUSTOMER'
);

-- 2. Category
CREATE TABLE category (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(500)
);

-- 3. Product
CREATE TABLE product (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_id BIGINT         NOT NULL,
    name        VARCHAR(150)   NOT NULL,
    base_price  DECIMAL(10, 2) NOT NULL CHECK (base_price > 0),
    description VARCHAR(1000),
    stock       INT            NOT NULL DEFAULT 0 CHECK (stock >= 0),
    CONSTRAINT fk_product_category
        FOREIGN KEY (category_id) REFERENCES category (id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

-- 4. Bag_Size
CREATE TABLE bag_size (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    weight_grams     INT           NOT NULL UNIQUE CHECK (weight_grams > 0),
    price_multiplier DECIMAL(5, 2) NOT NULL CHECK (price_multiplier > 0)
);

-- 5. Grind_Option
CREATE TABLE grind_option (
    id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

-- 6. Orders
CREATE TABLE orders (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT      NOT NULL,
    order_date  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status      VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    CONSTRAINT fk_orders_user
        FOREIGN KEY (user_id) REFERENCES users (id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

-- 7. Order_Item
CREATE TABLE order_item (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    orders_id   BIGINT         NOT NULL,
    product_id  BIGINT         NOT NULL,
    bag_size_id BIGINT         NOT NULL,
    grind_id    BIGINT         NOT NULL,
    quantity    INT            NOT NULL CHECK (quantity > 0),
    unit_price  DECIMAL(10, 2) NOT NULL CHECK (unit_price > 0),
    CONSTRAINT fk_order_item_order
        FOREIGN KEY (orders_id) REFERENCES orders (id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_order_item_product
        FOREIGN KEY (product_id) REFERENCES product (id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_order_item_bag_size
        FOREIGN KEY (bag_size_id) REFERENCES bag_size (id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_order_item_grind
        FOREIGN KEY (grind_id) REFERENCES grind_option (id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

-- ============================================================================
-- Pre-determined Data
-- ============================================================================

INSERT INTO category (name, description) VALUES
    ('Single Origin', 'Traceable beans sourced from a single region or farm for distinct terroir notes.'),
    ('Espresso Blend', 'Balanced, full-bodied blends roasted specifically for rich espresso extraction.'),
    ('Filter Roast', 'Light-to-medium roasts crafted to highlight clarity and aromatics in pour-over brewing.'),
    ('Decaf', 'Swiss Water Process decaffeinated beans retaining full flavor without the caffeine.');

INSERT INTO bag_size (weight_grams, price_multiplier) VALUES
    (250,  1.00),
    (500,  1.85),
    (1000, 3.50);

INSERT INTO grind_option (name) VALUES
    ('Whole Bean'),
    ('Espresso (Fine)'),
    ('Pour Over (Medium-Fine)'),
    ('Drip / Filter (Medium)'),
    ('French Press (Coarse)');

INSERT INTO product (category_id, name, base_price, description, stock) VALUES
    (1, 'Ethiopia Yirgacheffe Washed', 48.00, 'Floral jasmine, bergamot, and white peach finish. Light-medium roast.', 45),
    (1, 'Colombia Huila Pink Bourbon', 52.00, 'Juicy red berries, caramel sweetness, and bright citrus acidity.', 30),
    (2, 'Kuala Lumpur House Espresso', 42.00, 'Dark chocolate, roasted hazelnut, and brown sugar crema.', 60),
    (2, 'Velvet Crema Dark Blend', 44.00, 'Bold cocoa, toasted almond, and low acidity ideal for milk drinks.', 50),
    (3, 'Kenya Nyeri AA', 55.00, 'Vibrant blackcurrant, grapefruit, and syrupy body for V60 and Chemex.', 25),
    (4, 'Colombia Sugarcane Decaf', 46.00, 'Naturally decaffeinated with notes of milk chocolate and sweet plum.', 35);

-- Sample customers all use the password Password1. The admin is the last row (id 4).
INSERT INTO users (name, email, phone, address, password, role) VALUES
    ('Joseph', 'joseph@gmail.com', '012-3456789', '18 Jalan Bangsar, 59100 Kuala Lumpur', 'Password1', 'CUSTOMER'),
    ('Bennett', 'bennett@gmail.com', '016-8821940', '42 Jalan SS2/66, 47300 Petaling Jaya, Selangor', 'Password1', 'CUSTOMER'),
    ('Alan', 'alan@gmail.com', '019-7745123', '9 Persiaran Gurney, 10250 George Town, Penang', 'Password1', 'CUSTOMER'),
    ('Admin', 'admin@coffee.com', '0000', 'Store office', 'Admin@123', 'ADMIN');

INSERT INTO orders (user_id, order_date, status) VALUES
    (1, '2026-11-25 10:15:00', 'DELIVERED'),
    (2, '2026-11-27 14:40:00', 'PROCESSING'),
    (3, '2026-11-28 09:20:00', 'PENDING');

INSERT INTO order_item (orders_id, product_id, bag_size_id, grind_id, quantity, unit_price) VALUES
    (1, 1, 1, 3, 2, 48.00),
    (1, 3, 2, 2, 1, 77.70),
    (2, 2, 1, 1, 1, 52.00),
    (2, 5, 1, 3, 1, 55.00),
    (3, 4, 3, 1, 1, 154.00),
    (3, 6, 1, 5, 2, 46.00);

    
