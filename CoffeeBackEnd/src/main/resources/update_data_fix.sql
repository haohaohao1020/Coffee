USE coffee_shop;

-- 确保用户数据存在
INSERT IGNORE INTO user (id, phone, nickname, member_level, member_level_name, points, total_spent) VALUES 
(1, '13800138001', '张三', 1, '普通会员', 100, 156.00),
(2, '13800138002', '李四', 2, '银卡会员', 200, 320.00),
(3, '13800138003', '王五', 1, '普通会员', 50, 88.00),
(4, '13800138004', '赵六', 3, '金卡会员', 500, 1200.00),
(5, '13800138005', '钱七', 1, '普通会员', 20, 45.00);

-- 确保分类数据是中文
UPDATE category SET name = '热销推荐' WHERE id = 1;
UPDATE category SET name = '经典咖啡' WHERE id = 2;
UPDATE category SET name = '特调咖啡' WHERE id = 3;
UPDATE category SET name = '新鲜奶饮' WHERE id = 4;
UPDATE category SET name = '精选甜品' WHERE id = 5;
UPDATE category SET name = '美味小食' WHERE id = 6;

-- 确保商品数据是中文
UPDATE goods SET name = '美式咖啡' WHERE id = 1;
UPDATE goods SET name = '拿铁咖啡' WHERE id = 2;
UPDATE goods SET name = '焦糖玛奇朵' WHERE id = 3;
UPDATE goods SET name = '燕麦拿铁' WHERE id = 4;
UPDATE goods SET name = '提拉米苏' WHERE id = 5;
UPDATE goods SET name = '芝士蛋糕' WHERE id = 6;
UPDATE goods SET name = '可颂面包' WHERE id = 7;
UPDATE goods SET name = '冰美式' WHERE id = 8;
UPDATE goods SET name = '抹茶拿铁' WHERE id = 9;
UPDATE goods SET name = '芒果奶昔' WHERE id = 10;

-- 更新商品销量和库存，确保有数据用于统计
UPDATE goods SET sales = 1256, stock = 999, status = 1 WHERE id = 1;
UPDATE goods SET sales = 2341, stock = 999, status = 1 WHERE id = 2;
UPDATE goods SET sales = 892, stock = 999, status = 1 WHERE id = 3;
UPDATE goods SET sales = 567, stock = 999, status = 1 WHERE id = 4;
UPDATE goods SET sales = 423, stock = 50, status = 1 WHERE id = 5;
UPDATE goods SET sales = 312, stock = 0, status = 0 WHERE id = 6;
UPDATE goods SET sales = 678, stock = 100, status = 1 WHERE id = 7;
UPDATE goods SET sales = 1543, stock = 999, status = 1 WHERE id = 8;
UPDATE goods SET sales = 789, stock = 999, status = 1 WHERE id = 9;
UPDATE goods SET sales = 456, stock = 999, status = 1 WHERE id = 10;

-- 添加更多测试订单数据
INSERT IGNORE INTO order_info (id, order_no, user_id, phone, order_type, status, pick_up_no, total_amount, discount_amount, pay_amount, pay_method, remark, pay_time, create_time) VALUES 
(1, '202605120001', 1, '13800138001', 'eat', 'completed', 'A001', 25.00, 0.00, 25.00, 'wechat', '少糖', NOW(), NOW()),
(2, '202605120002', 2, '13800138002', 'takeaway', 'completed', 'A002', 32.00, 5.00, 27.00, 'alipay', NULL, NOW(), NOW()),
(3, '202605120003', 3, '13800138003', 'eat', 'making', 'A003', 18.00, 0.00, 18.00, 'wechat', NULL, NOW(), NOW()),
(4, '202605120004', 4, '13800138004', 'takeaway', 'pending', 'A004', 58.00, 10.00, 48.00, 'wechat', '打包', NOW(), NOW()),
(5, '202605120005', 1, '13800138001', 'eat', 'completed', 'A005', 35.00, 0.00, 35.00, 'alipay', NULL, NOW(), NOW()),
(6, '202605120006', 5, '13800138005', 'takeaway', 'completed', 'A006', 22.00, 0.00, 22.00, 'wechat', NULL, NOW(), NOW());

-- 添加订单商品明细
INSERT IGNORE INTO order_item (id, order_id, order_no, goods_id, goods_name, goods_image, specs, toppings, price, quantity) VALUES 
(1, 1, '202605120001', 2, '拿铁咖啡', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=latte%20coffee%20with%20beautiful%20latte%20art%20in%20white%20cup%20professional&image_size=square', '中杯,热饮,少糖', '奶盖', 25.00, 1),
(2, 2, '202605120002', 3, '焦糖玛奇朵', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=caramel%20macchiato%20coffee%20with%20caramel%20drizzle%20professional%20photo&image_size=square', '大杯,冰饮', '额外焦糖', 32.00, 1),
(3, 3, '202605120003', 1, '美式咖啡', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fresh%20americano%20coffee%20in%20paper%20cup%20professional%20food%20photography&image_size=square', '中杯,热饮,无糖', NULL, 18.00, 1),
(4, 4, '202605120004', 5, '提拉米苏', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=delicious%20tiramisu%20cake%20slice%20with%20cocoa%20powder%20dessert%20photography&image_size=square', NULL, NULL, 35.00, 1),
(5, 4, '202605120004', 2, '拿铁咖啡', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=latte%20coffee%20with%20beautiful%20latte%20art%20in%20white%20cup%20professional&image_size=square', '中杯,热饮,全糖', NULL, 23.00, 1),
(6, 5, '202605120005', 5, '提拉米苏', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=delicious%20tiramisu%20cake%20slice%20with%20cocoa%20powder%20dessert%20photography&image_size=square', NULL, NULL, 35.00, 1),
(7, 6, '202605120006', 10, '芒果奶昔', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fresh%20mango%20smoothie%20milkshake%20with%20mango%20slices%20summer%20drink&image_size=square', '中杯,正常冰', NULL, 22.00, 1);

SELECT '数据库更新完成！' AS status;
