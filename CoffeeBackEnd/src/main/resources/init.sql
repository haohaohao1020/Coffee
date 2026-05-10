CREATE DATABASE IF NOT EXISTS coffee_shop DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE coffee_shop;

DROP TABLE IF EXISTS user;
CREATE TABLE user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    phone VARCHAR(20) NOT NULL UNIQUE,
    nickname VARCHAR(50) DEFAULT NULL,
    avatar VARCHAR(500) DEFAULT NULL,
    member_level INT DEFAULT 1,
    member_level_name VARCHAR(20) DEFAULT 'Normal Member',
    points INT DEFAULT 0,
    total_spent DECIMAL(10,2) DEFAULT 0.00,
    join_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS store;
CREATE TABLE store (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    logo VARCHAR(500) DEFAULT NULL,
    business_hours VARCHAR(50) DEFAULT NULL,
    address VARCHAR(255) DEFAULT NULL,
    phone VARCHAR(20) DEFAULT NULL,
    announcement VARCHAR(500) DEFAULT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS category;
CREATE TABLE category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    icon VARCHAR(50) DEFAULT NULL,
    sort INT DEFAULT 0,
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_sort (sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS goods;
CREATE TABLE goods (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    category_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    image VARCHAR(500) DEFAULT NULL,
    price DECIMAL(10,2) NOT NULL,
    original_price DECIMAL(10,2) DEFAULT NULL,
    description VARCHAR(500) DEFAULT NULL,
    sales INT DEFAULT 0,
    stock INT DEFAULT 0,
    is_hot TINYINT DEFAULT 0,
    is_new TINYINT DEFAULT 0,
    status TINYINT DEFAULT 1,
    specs TEXT DEFAULT NULL,
    toppings TEXT DEFAULT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_category_id (category_id),
    INDEX idx_is_hot (is_hot),
    INDEX idx_is_new (is_new),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS coupon;
CREATE TABLE coupon (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(20) NOT NULL,
    value DECIMAL(10,2) NOT NULL,
    min_amount DECIMAL(10,2) DEFAULT 0.00,
    description VARCHAR(255) DEFAULT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS user_coupon;
CREATE TABLE user_coupon (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    coupon_id BIGINT NOT NULL,
    status TINYINT DEFAULT 0,
    used_time DATETIME DEFAULT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_user_id (user_id),
    INDEX idx_coupon_id (coupon_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS order_info;
CREATE TABLE order_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(50) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    phone VARCHAR(20) DEFAULT NULL,
    order_type VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'pending',
    pick_up_no VARCHAR(20) DEFAULT NULL,
    total_amount DECIMAL(10,2) DEFAULT 0.00,
    discount_amount DECIMAL(10,2) DEFAULT 0.00,
    pay_amount DECIMAL(10,2) DEFAULT 0.00,
    pay_method VARCHAR(20) DEFAULT NULL,
    coupon_id BIGINT DEFAULT NULL,
    remark VARCHAR(255) DEFAULT NULL,
    pay_time DATETIME DEFAULT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_order_no (order_no),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS order_item;
CREATE TABLE order_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    order_no VARCHAR(50) NOT NULL,
    goods_id BIGINT NOT NULL,
    goods_name VARCHAR(100) NOT NULL,
    goods_image VARCHAR(500) DEFAULT NULL,
    specs VARCHAR(255) DEFAULT NULL,
    toppings VARCHAR(255) DEFAULT NULL,
    price DECIMAL(10,2) NOT NULL,
    quantity INT NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_order_id (order_id),
    INDEX idx_order_no (order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS cart;
CREATE TABLE cart (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    goods_id BIGINT NOT NULL,
    goods_name VARCHAR(100) NOT NULL,
    goods_image VARCHAR(500) DEFAULT NULL,
    specs VARCHAR(255) DEFAULT NULL,
    toppings VARCHAR(255) DEFAULT NULL,
    specs_key VARCHAR(100) DEFAULT NULL,
    price DECIMAL(10,2) NOT NULL,
    quantity INT NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_user_id (user_id),
    INDEX idx_user_specs (user_id, goods_id, specs_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS activity;
CREATE TABLE activity (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(100) NOT NULL,
    content TEXT,
    image VARCHAR(500) DEFAULT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO store (name, logo, business_hours, address, phone, announcement) VALUES 
('Coffee Time Flagship Store', 
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=elegant%20coffee%20shop%20logo%20minimalist%20design%20warm%20brown%20colors&image_size=square', 
 '08:00 - 22:00', 
 'Beijing Chaoyang District Jianguo Road 88 Wanda Plaza 1F', 
 '400-888-8888', 
 'Welcome to Coffee Time! New arrivals, buy one get one 50% off!');

INSERT INTO category (id, name, icon, sort, status) VALUES 
(1, 'Hot Sales', NULL, 0, 1),
(2, 'Classic Coffee', NULL, 1, 1),
(3, 'Special Coffee', NULL, 2, 1),
(4, 'Fresh Milk', NULL, 3, 1),
(5, 'Desserts', NULL, 4, 1),
(6, 'Snacks', NULL, 5, 1);

INSERT INTO goods (id, category_id, name, image, price, original_price, description, sales, stock, is_hot, is_new, status, specs, toppings) VALUES 
(1, 2, 'Americano', 
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fresh%20americano%20coffee%20in%20paper%20cup%20professional%20food%20photography&image_size=square', 
 18.00, 25.00, 'Classic Americano, rich aroma', 1256, 999, 1, 0, 1, 
 '{"cupSize":[{"name":"Medium","price":0},{"name":"Large","price":4}],"temperature":[{"name":"Hot"},{"name":"Iced"}],"sweetness":[{"name":"No sugar"},{"name":"Less sugar"},{"name":"Half sugar"},{"name":"Full sugar"}]}',
 '[{"id":1,"name":"Espresso shot","price":5},{"id":2,"name":"Milk foam","price":6}]'),

(2, 2, 'Latte', 
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=latte%20coffee%20with%20beautiful%20latte%20art%20in%20white%20cup%20professional&image_size=square', 
 25.00, 32.00, 'Silky latte, rich milk flavor', 2341, 999, 1, 0, 1,
 '{"cupSize":[{"name":"Medium","price":0},{"name":"Large","price":5}],"temperature":[{"name":"Hot"},{"name":"Iced"}],"sweetness":[{"name":"No sugar"},{"name":"Less sugar"},{"name":"Half sugar"},{"name":"Full sugar"}],"ice":[{"name":"No ice"},{"name":"Less ice"},{"name":"Normal ice"}]}',
 '[{"id":1,"name":"Espresso shot","price":5},{"id":2,"name":"Milk foam","price":6},{"id":3,"name":"Hazelnut syrup","price":3}]'),

(3, 3, 'Caramel Macchiato', 
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=caramel%20macchiato%20coffee%20with%20caramel%20drizzle%20professional%20photo&image_size=square', 
 32.00, 38.00, 'Sweet caramel, rich layers', 892, 999, 1, 1, 1,
 '{"cupSize":[{"name":"Medium","price":0},{"name":"Large","price":6}],"temperature":[{"name":"Hot"},{"name":"Iced"}],"sweetness":[{"name":"No sugar"},{"name":"Less sugar"},{"name":"Half sugar"},{"name":"Full sugar"}]}',
 '[{"id":1,"name":"Extra caramel","price":3}]'),

(4, 4, 'Oat Milk Latte', 
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=oat%20milk%20latte%20coffee%20vegan%20healthy%20beverage%20professional&image_size=square', 
 28.00, 35.00, 'Healthy oat milk, natural aroma', 567, 999, 0, 1, 1,
 '{"cupSize":[{"name":"Medium","price":0},{"name":"Large","price":5}],"temperature":[{"name":"Hot"},{"name":"Iced"}],"sweetness":[{"name":"No sugar"},{"name":"Less sugar"},{"name":"Half sugar"}]}',
 '[]'),

(5, 5, 'Tiramisu', 
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=delicious%20tiramisu%20cake%20slice%20with%20cocoa%20powder%20dessert%20photography&image_size=square', 
 35.00, 42.00, 'Classic Italian dessert, melts in mouth', 423, 50, 1, 0, 1,
 '{}',
 '[]'),

(6, 5, 'Cheesecake', 
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=creamy%20cheesecake%20slice%20with%20fresh%20strawberries%20dessert&image_size=square', 
 28.00, 35.00, 'Rich cheese, creamy texture', 312, 0, 0, 0, 0,
 '{}',
 '[]'),

(7, 6, 'Croissant', 
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fresh%20golden%20croissant%20buttery%20flaky%20pastry%20bakery&image_size=square', 
 15.00, 18.00, 'Crispy outside, tender inside, buttery aroma', 678, 100, 1, 0, 1,
 '{}',
 '[]'),

(8, 2, 'Iced Americano', 
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iced%20americano%20coffee%20with%20ice%20cubes%20refreshing%20summer%20drink&image_size=square', 
 20.00, 26.00, 'Refreshing iced Americano', 1543, 999, 1, 0, 1,
 '{"cupSize":[{"name":"Medium","price":0},{"name":"Large","price":4}],"ice":[{"name":"Less ice"},{"name":"Normal ice"},{"name":"More ice"}]}',
 '[{"id":1,"name":"Espresso shot","price":5}]'),

(9, 3, 'Matcha Latte', 
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=matcha%20green%20tea%20latte%20in%20glass%20cup%20healthy%20beverage&image_size=square', 
 26.00, 32.00, 'Japanese matcha, fresh aftertaste', 789, 999, 0, 1, 1,
 '{"cupSize":[{"name":"Medium","price":0},{"name":"Large","price":5}],"temperature":[{"name":"Hot"},{"name":"Iced"}],"sweetness":[{"name":"No sugar"},{"name":"Less sugar"},{"name":"Half sugar"},{"name":"Full sugar"}]}',
 '[{"id":2,"name":"Milk foam","price":6}]'),

(10, 4, 'Mango Smoothie', 
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fresh%20mango%20smoothie%20milkshake%20with%20mango%20slices%20summer%20drink&image_size=square', 
 22.00, 28.00, 'Fresh mango, sweet and refreshing', 456, 999, 0, 1, 1,
 '{"cupSize":[{"name":"Medium","price":0},{"name":"Large","price":4}],"ice":[{"name":"Less ice"},{"name":"Normal ice"},{"name":"More ice"}]}',
 '[]');

INSERT INTO coupon (id, name, type, value, min_amount, description, start_time, end_time, status) VALUES 
(1, 'New User Coupon', 'discount', 10.00, 30.00, 'Save 10 on orders over 30', '2026-05-01 00:00:00', '2026-12-31 23:59:59', 1),
(2, 'Save 15 on 50', 'discount', 15.00, 50.00, 'Save 15 on orders over 50', '2026-05-01 00:00:00', '2026-06-30 23:59:59', 1),
(3, '20% Off Coupon', 'percent', 0.80, 20.00, '20% off everything', '2026-05-01 00:00:00', '2026-05-31 23:59:59', 1);

INSERT INTO activity (id, title, content, image, start_time, end_time, status) VALUES 
(1, 'Grand Opening Sale', 
 'Buy one get one free on all drinks!', 
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=coffee%20shop%20grand%20opening%20promotion%20poster%20warm%20colors&image_size=landscape_16_9', 
 '2026-05-01 00:00:00', 
 '2026-12-31 23:59:59', 
 1);

ALTER TABLE category AUTO_INCREMENT = 7;
ALTER TABLE goods AUTO_INCREMENT = 11;
ALTER TABLE coupon AUTO_INCREMENT = 4;
ALTER TABLE activity AUTO_INCREMENT = 2;

SELECT 'Database initialized!' AS status;
