-- 咖啡店顾客自助点单系统数据库建表SQL
-- 包含完整的前端Mock数据

CREATE DATABASE IF NOT EXISTS coffee_shop DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE coffee_shop;

-- 用户表
DROP TABLE IF EXISTS user;
CREATE TABLE user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    phone VARCHAR(20) NOT NULL UNIQUE COMMENT '手机号',
    nickname VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    avatar VARCHAR(500) DEFAULT NULL COMMENT '头像',
    member_level INT DEFAULT 1 COMMENT '会员等级：1-普通会员，2-银卡会员，3-金卡会员',
    member_level_name VARCHAR(20) DEFAULT '普通会员' COMMENT '会员等级名称',
    points INT DEFAULT 0 COMMENT '积分',
    total_spent DECIMAL(10,2) DEFAULT 0.00 COMMENT '累计消费',
    join_date DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记：0-未删除，1-已删除',
    INDEX idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 门店表
DROP TABLE IF EXISTS store;
CREATE TABLE store (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '门店ID',
    name VARCHAR(100) NOT NULL COMMENT '门店名称',
    logo VARCHAR(500) DEFAULT NULL COMMENT '门店Logo',
    business_hours VARCHAR(50) DEFAULT NULL COMMENT '营业时间',
    address VARCHAR(255) DEFAULT NULL COMMENT '地址',
    phone VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    announcement VARCHAR(500) DEFAULT NULL COMMENT '公告',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门店表';

-- 商品分类表
DROP TABLE IF EXISTS category;
CREATE TABLE category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    icon VARCHAR(50) DEFAULT NULL COMMENT '分类图标',
    sort INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX idx_sort (sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- 商品表
DROP TABLE IF EXISTS goods;
CREATE TABLE goods (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '商品ID',
    category_id BIGINT NOT NULL COMMENT '分类ID',
    name VARCHAR(100) NOT NULL COMMENT '商品名称',
    image VARCHAR(500) DEFAULT NULL COMMENT '商品图片',
    price DECIMAL(10,2) NOT NULL COMMENT '售价',
    original_price DECIMAL(10,2) DEFAULT NULL COMMENT '原价',
    description VARCHAR(500) DEFAULT NULL COMMENT '商品描述',
    sales INT DEFAULT 0 COMMENT '销量',
    stock INT DEFAULT 0 COMMENT '库存',
    is_hot TINYINT DEFAULT 0 COMMENT '是否热销：1-是，0-否',
    is_new TINYINT DEFAULT 0 COMMENT '是否新品：1-是，0-否',
    status TINYINT DEFAULT 1 COMMENT '状态：1-上架，0-下架',
    specs TEXT DEFAULT NULL COMMENT '规格选项JSON',
    toppings TEXT DEFAULT NULL COMMENT '加料选项JSON',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX idx_category_id (category_id),
    INDEX idx_is_hot (is_hot),
    INDEX idx_is_new (is_new),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 优惠券表
DROP TABLE IF EXISTS coupon;
CREATE TABLE coupon (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '优惠券ID',
    name VARCHAR(100) NOT NULL COMMENT '优惠券名称',
    type VARCHAR(20) NOT NULL COMMENT '类型：discount-满减券，percent-折扣券',
    value DECIMAL(10,2) NOT NULL COMMENT '优惠值：满减金额或折扣率',
    min_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '最低消费金额',
    description VARCHAR(255) DEFAULT NULL COMMENT '描述',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券表';

-- 用户优惠券关联表
DROP TABLE IF EXISTS user_coupon;
CREATE TABLE user_coupon (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    coupon_id BIGINT NOT NULL COMMENT '优惠券ID',
    status TINYINT DEFAULT 0 COMMENT '状态：0-未使用，1-已使用，2-已过期',
    used_time DATETIME DEFAULT NULL COMMENT '使用时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX idx_user_id (user_id),
    INDEX idx_coupon_id (coupon_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券关联表';

-- 订单表
DROP TABLE IF EXISTS order_info;
CREATE TABLE order_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    phone VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    order_type VARCHAR(20) NOT NULL COMMENT '订单类型：eat-堂食，takeaway-外带',
    status VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT '订单状态：pending-待支付，making-制作中，completed-已完成，cancelled-已取消，refunding-退款中',
    pick_up_no VARCHAR(20) DEFAULT NULL COMMENT '取餐号',
    total_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '商品总金额',
    discount_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '优惠金额',
    pay_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '实付金额',
    pay_method VARCHAR(20) DEFAULT NULL COMMENT '支付方式：wechat-微信，alipay-支付宝',
    coupon_id BIGINT DEFAULT NULL COMMENT '使用的优惠券ID',
    remark VARCHAR(255) DEFAULT NULL COMMENT '订单备注',
    pay_time DATETIME DEFAULT NULL COMMENT '支付时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX idx_order_no (order_no),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 订单商品明细表
DROP TABLE IF EXISTS order_item;
CREATE TABLE order_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    order_no VARCHAR(50) NOT NULL COMMENT '订单号',
    goods_id BIGINT NOT NULL COMMENT '商品ID',
    goods_name VARCHAR(100) NOT NULL COMMENT '商品名称',
    goods_image VARCHAR(500) DEFAULT NULL COMMENT '商品图片',
    specs VARCHAR(255) DEFAULT NULL COMMENT '规格',
    toppings VARCHAR(255) DEFAULT NULL COMMENT '加料',
    price DECIMAL(10,2) NOT NULL COMMENT '单价',
    quantity INT NOT NULL COMMENT '数量',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX idx_order_id (order_id),
    INDEX idx_order_no (order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单商品明细表';

-- 购物车表
DROP TABLE IF EXISTS cart;
CREATE TABLE cart (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '购物车ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    goods_id BIGINT NOT NULL COMMENT '商品ID',
    goods_name VARCHAR(100) NOT NULL COMMENT '商品名称',
    goods_image VARCHAR(500) DEFAULT NULL COMMENT '商品图片',
    specs VARCHAR(255) DEFAULT NULL COMMENT '规格',
    toppings VARCHAR(255) DEFAULT NULL COMMENT '加料',
    specs_key VARCHAR(100) DEFAULT NULL COMMENT '规格唯一键',
    price DECIMAL(10,2) NOT NULL COMMENT '单价',
    quantity INT NOT NULL COMMENT '数量',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX idx_user_id (user_id),
    INDEX idx_user_specs (user_id, goods_id, specs_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- 活动表
DROP TABLE IF EXISTS activity;
CREATE TABLE activity (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '活动ID',
    title VARCHAR(100) NOT NULL COMMENT '活动标题',
    content TEXT COMMENT '活动内容',
    image VARCHAR(500) DEFAULT NULL COMMENT '活动图片',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动表';

-- ============================================================
-- 以下是完整的前端Mock数据（与mock.js一一对应）
-- ============================================================

-- 初始化门店数据（与前端mock.js一致）
INSERT INTO store (name, logo, business_hours, address, phone, announcement) VALUES 
('咖啡时光旗舰店', 
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=elegant%20coffee%20shop%20logo%20minimalist%20design%20warm%20brown%20colors&image_size=square', 
 '08:00 - 22:00', 
 '北京市朝阳区建国路88号万达广场1层', 
 '400-888-8888', 
 '欢迎光临咖啡时光！本店新品上市，第二杯半价~ 到店扫码点单更优惠。');

-- 初始化商品分类数据（与前端mock.js一致）
INSERT INTO category (id, name, icon, sort, status) VALUES 
(1, '热销推荐', '🔥', 0, 1),
(2, '经典咖啡', '☕', 1, 1),
(3, '特调咖啡', '✨', 2, 1),
(4, '新鲜奶饮', '🥛', 3, 1),
(5, '精选甜品', '🍰', 4, 1),
(6, '美味小食', '🥐', 5, 1);

-- 初始化商品数据（与前端mock.js完全一致，10个商品）
INSERT INTO goods (id, category_id, name, image, price, original_price, description, sales, stock, is_hot, is_new, status, specs, toppings) VALUES 
(1, 2, '美式咖啡', 
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fresh%20americano%20coffee%20in%20paper%20cup%20professional%20food%20photography&image_size=square', 
 18.00, 25.00, '经典美式，醇香浓郁', 1256, 999, 1, 0, 1, 
 '{"cupSize":[{"name":"中杯","price":0},{"name":"大杯","price":4}],"temperature":[{"name":"热饮"},{"name":"冰饮"}],"sweetness":[{"name":"无糖"},{"name":"少糖"},{"name":"半糖"},{"name":"全糖"}]}',
 '[{"id":1,"name":"浓缩咖啡","price":5},{"id":2,"name":"奶盖","price":6}]'),

(2, 2, '拿铁咖啡', 
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=latte%20coffee%20with%20beautiful%20latte%20art%20in%20white%20cup%20professional&image_size=square', 
 25.00, 32.00, '丝滑拿铁，奶香浓郁', 2341, 999, 1, 0, 1,
 '{"cupSize":[{"name":"中杯","price":0},{"name":"大杯","price":5}],"temperature":[{"name":"热饮"},{"name":"冰饮"}],"sweetness":[{"name":"无糖"},{"name":"少糖"},{"name":"半糖"},{"name":"全糖"}],"ice":[{"name":"去冰"},{"name":"少冰"},{"name":"正常冰"}]}',
 '[{"id":1,"name":"浓缩咖啡","price":5},{"id":2,"name":"奶盖","price":6},{"id":3,"name":"榛果糖浆","price":3}]'),

(3, 3, '焦糖玛奇朵', 
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=caramel%20macchiato%20coffee%20with%20caramel%20drizzle%20professional%20photo&image_size=square', 
 32.00, 38.00, '香甜焦糖，层次丰富', 892, 999, 1, 1, 1,
 '{"cupSize":[{"name":"中杯","price":0},{"name":"大杯","price":6}],"temperature":[{"name":"热饮"},{"name":"冰饮"}],"sweetness":[{"name":"无糖"},{"name":"少糖"},{"name":"半糖"},{"name":"全糖"}]}',
 '[{"id":1,"name":"额外焦糖","price":3}]'),

(4, 4, '燕麦拿铁', 
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=oat%20milk%20latte%20coffee%20vegan%20healthy%20beverage%20professional&image_size=square', 
 28.00, 35.00, '健康燕麦，自然醇香', 567, 999, 0, 1, 1,
 '{"cupSize":[{"name":"中杯","price":0},{"name":"大杯","price":5}],"temperature":[{"name":"热饮"},{"name":"冰饮"}],"sweetness":[{"name":"无糖"},{"name":"少糖"},{"name":"半糖"}]}',
 '[]'),

(5, 5, '提拉米苏', 
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=delicious%20tiramisu%20cake%20slice%20with%20cocoa%20powder%20dessert%20photography&image_size=square', 
 35.00, 42.00, '经典意式甜品，入口即化', 423, 50, 1, 0, 1,
 '{}',
 '[]'),

(6, 5, '芝士蛋糕', 
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=creamy%20cheesecake%20slice%20with%20fresh%20strawberries%20dessert&image_size=square', 
 28.00, 35.00, '浓郁芝士，细腻绵密', 312, 0, 0, 0, 0,
 '{}',
 '[]'),

(7, 6, '可颂面包', 
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fresh%20golden%20croissant%20buttery%20flaky%20pastry%20bakery&image_size=square', 
 15.00, 18.00, '外酥里嫩，黄油香浓', 678, 100, 1, 0, 1,
 '{}',
 '[]'),

(8, 2, '冰美式', 
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iced%20americano%20coffee%20with%20ice%20cubes%20refreshing%20summer%20drink&image_size=square', 
 20.00, 26.00, '清爽冰美式，提神醒脑', 1543, 999, 1, 0, 1,
 '{"cupSize":[{"name":"中杯","price":0},{"name":"大杯","price":4}],"ice":[{"name":"少冰"},{"name":"正常冰"},{"name":"多冰"}]}',
 '[{"id":1,"name":"浓缩咖啡","price":5}]'),

(9, 3, '抹茶拿铁', 
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=matcha%20green%20tea%20latte%20in%20glass%20cup%20healthy%20beverage&image_size=square', 
 26.00, 32.00, '日式抹茶，清新回甘', 789, 999, 0, 1, 1,
 '{"cupSize":[{"name":"中杯","price":0},{"name":"大杯","price":5}],"temperature":[{"name":"热饮"},{"name":"冰饮"}],"sweetness":[{"name":"无糖"},{"name":"少糖"},{"name":"半糖"},{"name":"全糖"}]}',
 '[{"id":2,"name":"奶盖","price":6}]'),

(10, 4, '芒果奶昔', 
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fresh%20mango%20smoothie%20milkshake%20with%20mango%20slices%20summer%20drink&image_size=square', 
 22.00, 28.00, '新鲜芒果，甜蜜爽口', 456, 999, 0, 1, 1,
 '{"cupSize":[{"name":"中杯","price":0},{"name":"大杯","price":4}],"ice":[{"name":"少冰"},{"name":"正常冰"},{"name":"多冰"}]}',
 '[]');

-- 初始化优惠券数据（与前端mock.js一致）
INSERT INTO coupon (id, name, type, value, min_amount, description, start_time, end_time, status) VALUES 
(1, '新人专享券', 'discount', 10.00, 30.00, '满30减10', '2026-05-01 00:00:00', '2026-12-31 23:59:59', 1),
(2, '满50减15', 'discount', 15.00, 50.00, '满50减15', '2026-05-01 00:00:00', '2026-06-30 23:59:59', 1),
(3, '8折优惠券', 'percent', 0.80, 20.00, '全场8折', '2026-05-01 00:00:00', '2026-05-31 23:59:59', 1);

-- 初始化活动数据（与前端mock.js一致）
INSERT INTO activity (id, title, content, image, start_time, end_time, status) VALUES 
(1, '开业大酬宾', 
 '全场饮品买一送一！\n\n活动时间：5月1日-5月7日\n\n*本活动不与其他优惠同享', 
 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=coffee%20shop%20grand%20opening%20promotion%20poster%20warm%20colors&image_size=landscape_16_9', 
 '2026-05-01 00:00:00', 
 '2026-12-31 23:59:59', 
 1);

-- 重置自增ID，确保ID从1开始
ALTER TABLE category AUTO_INCREMENT = 7;
ALTER TABLE goods AUTO_INCREMENT = 11;
ALTER TABLE coupon AUTO_INCREMENT = 4;
ALTER TABLE activity AUTO_INCREMENT = 2;

SELECT '数据库初始化完成！' AS status;
