-- 咖啡店门店后台管理系统数据库扩展
-- 员工、角色、权限、库存、配方、操作日志等表

USE coffee_shop;

-- 员工表
DROP TABLE IF EXISTS employee;
CREATE TABLE employee (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '员工ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '账号',
    password VARCHAR(100) NOT NULL COMMENT '密码(BCrypt加密)',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    phone VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    avatar VARCHAR(500) DEFAULT NULL COMMENT '头像',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    status TINYINT DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
    last_login_time DATETIME DEFAULT NULL COMMENT '最后登录时间',
    last_login_ip VARCHAR(50) DEFAULT NULL COMMENT '最后登录IP',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX idx_username (username),
    INDEX idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工表';

-- 角色表
DROP TABLE IF EXISTS role;
CREATE TABLE role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    name VARCHAR(50) NOT NULL UNIQUE COMMENT '角色名称',
    description VARCHAR(255) DEFAULT NULL COMMENT '角色描述',
    permissions TEXT COMMENT '权限ID列表(JSON数组)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 权限表
DROP TABLE IF EXISTS permission;
CREATE TABLE permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '权限ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父权限ID',
    name VARCHAR(50) NOT NULL COMMENT '权限名称',
    code VARCHAR(100) DEFAULT NULL COMMENT '权限编码',
    type TINYINT DEFAULT 1 COMMENT '类型：1-菜单，2-按钮',
    path VARCHAR(200) DEFAULT NULL COMMENT '路由路径',
    icon VARCHAR(50) DEFAULT NULL COMMENT '图标',
    sort INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- 原料表
DROP TABLE IF EXISTS material;
CREATE TABLE material (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '原料ID',
    name VARCHAR(100) NOT NULL COMMENT '原料名称',
    category VARCHAR(50) NOT NULL COMMENT '类别：beans-咖啡豆，milk-牛奶/奶制品，syrup-糖浆/酱料，packaging-杯具/包装，other-其他',
    unit VARCHAR(20) NOT NULL COMMENT '单位：g,kg,ml,L,瓶,个等',
    current_stock DECIMAL(12,2) DEFAULT 0.00 COMMENT '当前库存',
    min_stock DECIMAL(12,2) DEFAULT 0.00 COMMENT '安全库存(预警阈值)',
    price DECIMAL(10,2) DEFAULT 0.00 COMMENT '入库单价',
    supplier VARCHAR(100) DEFAULT NULL COMMENT '供应商',
    last_inbound_time DATETIME DEFAULT NULL COMMENT '最近入库时间',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX idx_category (category),
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='原料表';

-- 库存变动记录表
DROP TABLE IF EXISTS stock_record;
CREATE TABLE stock_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    material_id BIGINT NOT NULL COMMENT '原料ID',
    type VARCHAR(20) NOT NULL COMMENT '类型：in-入库，out-出库，loss-损耗，check-盘点',
    quantity DECIMAL(12,2) NOT NULL COMMENT '变动数量',
    price DECIMAL(10,2) DEFAULT 0.00 COMMENT '单价(入库时)',
    before_stock DECIMAL(12,2) DEFAULT 0.00 COMMENT '变动前库存',
    after_stock DECIMAL(12,2) DEFAULT 0.00 COMMENT '变动后库存',
    supplier VARCHAR(100) DEFAULT NULL COMMENT '供应商(入库时)',
    operator_id BIGINT DEFAULT NULL COMMENT '操作人ID',
    operator_name VARCHAR(50) DEFAULT NULL COMMENT '操作人姓名',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX idx_material_id (material_id),
    INDEX idx_type (type),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存变动记录表';

-- 配方表
DROP TABLE IF EXISTS formula;
CREATE TABLE formula (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '配方ID',
    goods_id BIGINT NOT NULL UNIQUE COMMENT '商品ID',
    ingredients TEXT COMMENT '原料配比(JSON数组)',
    total_cost DECIMAL(10,2) DEFAULT 0.00 COMMENT '原料总成本',
    remark VARCHAR(500) DEFAULT NULL COMMENT '制作说明',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX idx_goods_id (goods_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配方表';

-- 充值记录表
DROP TABLE IF EXISTS recharge_record;
CREATE TABLE recharge_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    amount DECIMAL(10,2) NOT NULL COMMENT '充值金额',
    bonus_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '赠送金额',
    bonus_points INT DEFAULT 0 COMMENT '赠送积分',
    pay_method VARCHAR(20) DEFAULT NULL COMMENT '支付方式',
    operator_id BIGINT DEFAULT NULL COMMENT '操作人ID',
    operator_name VARCHAR(50) DEFAULT NULL COMMENT '操作人姓名',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX idx_user_id (user_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='充值记录表';

-- 操作日志表
DROP TABLE IF EXISTS operation_log;
CREATE TABLE operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    employee_id BIGINT NOT NULL COMMENT '员工ID',
    employee_name VARCHAR(50) DEFAULT NULL COMMENT '员工姓名',
    module VARCHAR(50) DEFAULT NULL COMMENT '模块',
    operation VARCHAR(100) DEFAULT NULL COMMENT '操作',
    method VARCHAR(50) DEFAULT NULL COMMENT '请求方法',
    path VARCHAR(200) DEFAULT NULL COMMENT '请求路径',
    params TEXT COMMENT '请求参数',
    result TEXT COMMENT '返回结果',
    ip VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
    status TINYINT DEFAULT 1 COMMENT '状态：1-成功，0-失败',
    error_msg VARCHAR(500) DEFAULT NULL COMMENT '错误信息',
    duration BIGINT DEFAULT 0 COMMENT '耗时(ms)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_employee_id (employee_id),
    INDEX idx_create_time (create_time),
    INDEX idx_module (module)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 门店配置表
DROP TABLE IF EXISTS store_config;
CREATE TABLE store_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '配置ID',
    config_key VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
    config_value TEXT COMMENT '配置值(JSON)',
    description VARCHAR(255) DEFAULT NULL COMMENT '描述',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门店配置表';

-- ============================================================
-- 初始化数据
-- ============================================================

-- 初始化权限数据
INSERT INTO permission (id, parent_id, name, code, type, path, icon, sort) VALUES 
-- 数据控制台
(1, 0, '数据控制台', 'dashboard', 1, '/dashboard', 'DataBoard', 1),
(11, 1, '查看数据', 'dashboard:view', 2, NULL, NULL, 1),
(12, 1, '导出报表', 'dashboard:export', 2, NULL, NULL, 2),
-- 商品管理
(2, 0, '商品管理', 'goods', 1, '/goods', 'Goods', 2),
(21, 2, '商品列表', 'goods:list', 1, '/goods/list', 'List', 1),
(22, 2, '商品新增', 'goods:add', 2, NULL, NULL, 2),
(23, 2, '商品编辑', 'goods:edit', 2, NULL, NULL, 3),
(24, 2, '商品删除', 'goods:delete', 2, NULL, NULL, 4),
(25, 2, '分类管理', 'goods:category', 1, '/goods/category', 'Folder', 5),
-- 订单管理
(3, 0, '订单管理', 'order', 1, '/order', 'Document', 3),
(31, 3, '订单列表', 'order:list', 1, '/order/list', 'List', 1),
(32, 3, '订单处理', 'order:handle', 2, NULL, NULL, 2),
(33, 3, '订单退款', 'order:refund', 2, NULL, NULL, 3),
(34, 3, '小票打印', 'order:print', 2, NULL, NULL, 4),
-- 会员管理
(4, 0, '会员管理', 'member', 1, '/member', 'User', 4),
(41, 4, '会员列表', 'member:list', 1, '/member/list', 'List', 1),
(42, 4, '会员编辑', 'member:edit', 2, NULL, NULL, 2),
(43, 4, '会员充值', 'member:recharge', 2, NULL, NULL, 3),
(44, 4, '积分管理', 'member:points', 2, NULL, NULL, 4),
-- 优惠券管理
(5, 0, '优惠券管理', 'coupon', 1, '/coupon', 'Ticket', 5),
(51, 5, '优惠券列表', 'coupon:list', 1, '/coupon/list', 'List', 1),
(52, 5, '优惠券创建', 'coupon:add', 2, NULL, NULL, 2),
(53, 5, '优惠券发放', 'coupon:issue', 2, NULL, NULL, 3),
-- 库存管理
(6, 0, '库存管理', 'stock', 1, '/stock', 'Box', 6),
(61, 6, '库存列表', 'stock:list', 1, '/stock/list', 'List', 1),
(62, 6, '入库出库', 'stock:operate', 2, NULL, NULL, 2),
(63, 6, '库存盘点', 'stock:check', 2, NULL, NULL, 3),
-- 配方管理
(7, 0, '配方管理', 'formula', 1, '/formula', 'CoffeeCup', 7),
(71, 7, '配方列表', 'formula:list', 1, '/formula/list', 'List', 1),
(72, 7, '配方编辑', 'formula:edit', 2, NULL, NULL, 2),
-- 员工管理
(8, 0, '员工管理', 'employee', 1, '/employee', 'UserFilled', 8),
(81, 8, '员工列表', 'employee:list', 1, '/employee/list', 'List', 1),
(82, 8, '员工新增', 'employee:add', 2, NULL, NULL, 2),
(83, 8, '角色管理', 'employee:role', 1, '/employee/role', 'Key', 3),
(84, 8, '权限配置', 'employee:permission', 2, NULL, NULL, 4),
-- 数据统计
(9, 0, '数据统计', 'statistics', 1, '/statistics', 'TrendCharts', 9),
(91, 9, '销售统计', 'statistics:sales', 1, '/statistics/sales', 'TrendCharts', 1),
(92, 9, '商品统计', 'statistics:goods', 1, '/statistics/goods', 'ShoppingCart', 2),
(93, 9, '数据导出', 'statistics:export', 2, NULL, NULL, 3),
-- 门店设置
(10, 0, '门店设置', 'setting', 1, '/setting', 'Setting', 10),
(101, 10, '基础设置', 'setting:store', 1, '/setting/store', 'Tools', 1);

-- 初始化角色数据
INSERT INTO role (id, name, description, permissions) VALUES 
(1, '店长', '拥有所有权限', '[1,11,12,2,21,22,23,24,25,3,31,32,33,34,4,41,42,43,44,5,51,52,53,6,61,62,63,7,71,72,8,81,82,83,84,9,91,92,93,10,101]'),
(2, '店员', '商品、订单、库存管理权限', '[1,11,2,21,22,3,31,32,6,61,62,7,71]'),
(3, '收银员', '订单、会员管理权限', '[1,11,3,31,32,34,4,41,43]');

-- 初始化员工数据(密码:123456, BCrypt加密)
INSERT INTO employee (id, username, password, real_name, phone, role_id, status, remark) VALUES 
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKol3iN6', '张店长', '13888888888', 1, 1, '系统管理员'),
(2, 'lisi', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKol3iN6', '李四', '13912345678', 2, 1, '店员'),
(3, 'wangwu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKol3iN6', '王五', '15087654321', 3, 1, '收银员');

-- 初始化原料数据
INSERT INTO material (name, category, unit, current_stock, min_stock, price, supplier) VALUES 
('浓缩咖啡豆(意式)', 'beans', 'kg', 15.5, 10.0, 85.00, '某咖啡豆供应商'),
('拿铁艺术咖啡豆', 'beans', 'kg', 25.0, 10.0, 95.00, '某咖啡豆供应商'),
('全脂牛奶', 'milk', 'L', 30.0, 50.0, 12.00, '某牛奶供应商'),
('燕麦奶', 'milk', 'L', 15.0, 10.0, 18.00, '某原料供应商'),
('奶盖粉', 'milk', 'kg', 12.0, 10.0, 68.00, '某原料供应商'),
('焦糖糖浆', 'syrup', '瓶', 3.0, 5.0, 45.00, '某糖浆供应商'),
('榛果糖浆', 'syrup', '瓶', 8.0, 5.0, 45.00, '某糖浆供应商'),
('香草糖浆', 'syrup', '瓶', 6.0, 5.0, 45.00, '某糖浆供应商'),
('抹茶粉', 'other', 'kg', 2.0, 5.0, 120.00, '某原料供应商'),
('一次性纸杯(中)', 'packaging', '个', 500, 200, 0.50, '某包装供应商'),
('一次性纸杯(大)', 'packaging', '个', 380, 200, 0.60, '某包装供应商'),
('一次性杯盖', 'packaging', '个', 1000, 300, 0.20, '某包装供应商'),
('吸管', 'packaging', '个', 2000, 500, 0.10, '某包装供应商'),
('打包袋', 'packaging', '个', 500, 200, 0.30, '某包装供应商');

-- 初始化配方数据
INSERT INTO formula (goods_id, ingredients, total_cost, remark) VALUES 
(1, '[{"id":1,"name":"浓缩咖啡豆(意式)","amount":18,"unit":"g","price":85.00}]', 1.53, '标准美式配方'),
(2, '[{"id":1,"name":"浓缩咖啡豆(意式)","amount":18,"unit":"g","price":85.00},{"id":3,"name":"全脂牛奶","amount":200,"unit":"ml","price":12.00}]', 3.93, '经典拿铁配方'),
(3, '[{"id":1,"name":"浓缩咖啡豆(意式)","amount":18,"unit":"g","price":85.00},{"id":3,"name":"全脂牛奶","amount":200,"unit":"ml","price":12.00},{"id":6,"name":"焦糖糖浆","amount":20,"unit":"ml","price":45.00}]', 5.73, '焦糖玛奇朵配方'),
(4, '[{"id":1,"name":"浓缩咖啡豆(意式)","amount":18,"unit":"g","price":85.00},{"id":4,"name":"燕麦奶","amount":200,"unit":"ml","price":18.00}]', 5.13, '健康燕麦配方'),
(8, '[{"id":1,"name":"浓缩咖啡豆(意式)","amount":18,"unit":"g","price":85.00}]', 1.53, '冰美式配方'),
(9, '[{"id":9,"name":"抹茶粉","amount":15,"unit":"g","price":120.00},{"id":3,"name":"全脂牛奶","amount":250,"unit":"ml","price":12.00}]', 4.80, '日式抹茶配方');

-- 初始化更多用户(会员)数据
INSERT INTO user (phone, nickname, member_level, member_level_name, points, total_spent) VALUES 
('13800000001', '咖啡爱好者', 3, '金卡会员', 2580, 3680.00),
('13800000002', '拿铁控', 2, '银卡会员', 1280, 1860.00),
('13800000003', '冰美式', 1, '普通会员', 320, 520.00),
('13800000004', '摩卡小姐', 2, '银卡会员', 980, 1450.00),
('13800000005', '卡布奇诺', 1, '普通会员', 150, 280.00),
('13800000006', '浓缩先生', 3, '金卡会员', 5200, 8500.00),
('13800000007', '抹茶达人', 1, '普通会员', 80, 120.00),
('13800000008', '焦糖控', 2, '银卡会员', 680, 1020.00),
('13800000009', '甜品控', 1, '普通会员', 200, 350.00),
('13800000010', '燕麦奶爱好者', 3, '金卡会员', 3200, 4800.00);

-- 初始化更多订单数据
INSERT INTO order_info (order_no, user_id, phone, order_type, status, pick_up_no, total_amount, discount_amount, pay_amount, pay_method, remark, pay_time) VALUES 
('ORD20260511A001', 1, '13800000001', 'eat', 'completed', '1001', 55.00, 0.00, 55.00, 'wechat', '', '2026-05-11 10:32:15'),
('ORD20260511A002', 2, '13800000002', 'takeaway', 'making', '1002', 24.00, 0.00, 24.00, 'wechat', '少糖少冰', '2026-05-11 10:28:20'),
('ORD20260511A003', 3, '13800000003', 'eat', 'completed', '1003', 67.00, 10.00, 57.00, 'alipay', '', '2026-05-11 10:25:30'),
('ORD20260511A004', 4, '13800000004', 'takeaway', 'completed', '1004', 26.00, 0.00, 26.00, 'wechat', '', '2026-05-11 10:20:15'),
('ORD20260511A005', 5, '13800000005', 'eat', 'cancelled', '1005', 48.00, 0.00, 48.00, NULL, '', NULL),
('ORD20260511A006', 6, '13800000006', 'takeaway', 'pending', '1006', 85.00, 15.00, 70.00, NULL, '', NULL),
('ORD20260511A007', 7, '13800000007', 'eat', 'making', '1007', 38.00, 0.00, 38.00, 'alipay', '', '2026-05-11 09:55:00'),
('ORD20260511A008', 8, '13800000008', 'eat', 'completed', '1008', 42.00, 0.00, 42.00, 'wechat', '', '2026-05-11 09:45:20'),
('ORD20260510B001', 1, '13800000001', 'takeaway', 'completed', '0986', 68.00, 0.00, 68.00, 'wechat', '', '2026-05-10 14:30:00'),
('ORD20260510B002', 2, '13800000002', 'eat', 'completed', '0987', 45.00, 0.00, 45.00, 'alipay', '', '2026-05-10 10:20:00'),
('ORD20260510B003', 9, '13800000009', 'eat', 'completed', '0988', 32.00, 0.00, 32.00, 'wechat', '', '2026-05-10 16:45:00'),
('ORD20260509C001', 10, '13800000010', 'takeaway', 'completed', '0901', 92.00, 0.00, 92.00, 'wechat', '', '2026-05-09 11:30:00'),
('ORD20260509C002', 6, '13800000006', 'eat', 'completed', '0902', 128.00, 15.00, 113.00, 'alipay', '', '2026-05-09 15:20:00');

-- 初始化订单商品明细
INSERT INTO order_item (order_id, order_no, goods_id, goods_name, goods_image, specs, toppings, price, quantity) VALUES 
(1, 'ORD20260511A001', 2, '拿铁咖啡', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=latte%20coffee&image_size=square', '大杯 热饮 半糖', '', 30.00, 1),
(1, 'ORD20260511A001', 7, '可颂面包', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=croissant&image_size=square', '', '', 15.00, 1),
(1, 'ORD20260511A001', 5, '提拉米苏', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=tiramisu%20cake&image_size=square', '', '', 35.00, 1),
(2, 'ORD20260511A002', 8, '冰美式', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iced%20americano&image_size=square', '大杯 少冰', '', 24.00, 1),
(3, 'ORD20260511A003', 3, '焦糖玛奇朵', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=caramel%20macchiato&image_size=square', '中杯 热饮', '', 32.00, 1),
(3, 'ORD20260511A003', 5, '提拉米苏', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=tiramisu%20cake&image_size=square', '', '', 35.00, 1),
(4, 'ORD20260511A004', 9, '抹茶拿铁', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=matcha%20latte&image_size=square', '中杯 热饮 半糖', '', 26.00, 1),
(5, 'ORD20260511A005', 1, '美式咖啡', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fresh%20americano%20coffee&image_size=square', '大杯 冰饮', '', 22.00, 1),
(5, 'ORD20260511A005', 2, '拿铁咖啡', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=latte%20coffee&image_size=square', '中杯 热饮', '', 26.00, 1),
(6, 'ORD20260511A006', 2, '拿铁咖啡', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=latte%20coffee&image_size=square', '大杯', '', 30.00, 2),
(6, 'ORD20260511A006', 5, '提拉米苏', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=tiramisu%20cake&image_size=square', '', '', 35.00, 1),
(7, 'ORD20260511A007', 9, '抹茶拿铁', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=matcha%20latte&image_size=square', '大杯 冰饮', '', 31.00, 1),
(7, 'ORD20260511A007', 7, '可颂面包', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=croissant&image_size=square', '', '', 15.00, 1),
(8, 'ORD20260511A008', 4, '燕麦拿铁', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=oat%20milk%20latte&image_size=square', '中杯 热饮', '', 28.00, 1),
(8, 'ORD20260511A008', 1, '美式咖啡', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fresh%20americano%20coffee&image_size=square', '中杯', '', 18.00, 1),
(9, 'ORD20260510B001', 2, '拿铁咖啡', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=latte%20coffee&image_size=square', '大杯', '', 30.00, 2),
(9, 'ORD20260510B001', 3, '焦糖玛奇朵', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=caramel%20macchiato&image_size=square', '中杯', '', 32.00, 1),
(10, 'ORD20260510B002', 2, '拿铁咖啡', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=latte%20coffee&image_size=square', '中杯', '', 25.00, 1),
(10, 'ORD20260510B002', 7, '可颂面包', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=croissant&image_size=square', '', '', 15.00, 1),
(11, 'ORD20260510B003', 3, '焦糖玛奇朵', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=caramel%20macchiato&image_size=square', '中杯', '', 32.00, 1),
(12, 'ORD20260509C001', 2, '拿铁咖啡', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=latte%20coffee&image_size=square', '大杯', '', 30.00, 2),
(12, 'ORD20260509C001', 4, '燕麦拿铁', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=oat%20milk%20latte&image_size=square', '大杯', '', 33.00, 1),
(13, 'ORD20260509C002', 2, '拿铁咖啡', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=latte%20coffee&image_size=square', '大杯', '', 30.00, 3),
(13, 'ORD20260509C002', 5, '提拉米苏', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=tiramisu%20cake&image_size=square', '', '', 35.00, 1);

-- 初始化更多优惠券
INSERT INTO coupon (name, type, value, min_amount, description, start_time, end_time, status) VALUES 
('新店开业券', 'discount', 20.00, 100.00, '满100减20', '2026-05-01 00:00:00', '2026-12-31 23:59:59', 1),
('会员日7折', 'percent', 0.70, 50.00, '会员专享7折', '2026-05-01 00:00:00', '2026-06-30 23:59:59', 1),
('满88减25', 'discount', 25.00, 88.00, '满88减25', '2026-05-15 00:00:00', '2026-06-15 23:59:59', 1),
('夏季饮品券', 'discount', 8.00, 30.00, '夏季饮品满30减8', '2026-06-01 00:00:00', '2026-08-31 23:59:59', 0);

-- 初始化用户优惠券
INSERT INTO user_coupon (user_id, coupon_id, status) VALUES 
(1, 1, 0),
(1, 2, 0),
(2, 1, 0),
(3, 1, 0),
(6, 2, 0),
(6, 3, 0),
(10, 1, 0),
(10, 3, 0);

-- 初始化门店配置
INSERT INTO store_config (config_key, config_value, description) VALUES 
('store_info', '{"name":"咖啡时光旗舰店","logo":"https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=elegant%20coffee%20shop%20logo%20minimalist%20design%20warm%20brown%20colors&image_size=square","phone":"400-888-8888","address":"北京市朝阳区建国路88号万达广场1层","longitude":"116.4074","latitude":"39.9042","announcement":"欢迎光临咖啡时光！本店新品上市，第二杯半价~ 到店扫码点单更优惠。"}', '门店基础信息'),
('business_hours', '{"startTime":"08:00","endTime":"22:00","isOpen":true,"restDays":[],"notice":"欢迎光临咖啡时光！我们精选全球优质咖啡豆，为您现磨现做每一杯咖啡。"}', '营业时间设置'),
('fee_setting', '{"packingFee":2.00,"freePackingAmount":50.00,"deliveryFee":5.00,"minOrderAmount":20.00,"freeDeliveryAmount":80.00,"deliveryRadius":3.0}', '费用设置'),
('print_setting', '{"printerIp":"192.168.1.100","printerPort":"9100","title":"咖啡时光","footer":"感谢您的光临，欢迎再次惠顾！","copyCount":1,"autoPrint":true,"printEvents":["payment","complete"]}', '打印设置'),
('system_setting', '{"orderCancelTime":15,"orderCompleteTime":12,"orderRing":true,"orderVoice":true,"pointsPerYuan":1,"pointsValidDays":365,"memberDiscount":true,"normalDiscount":9.5,"silverDiscount":9.0,"goldDiscount":8.5}', '系统设置');

SELECT '管理后台数据库扩展完成！' AS status;
