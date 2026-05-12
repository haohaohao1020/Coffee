USE coffee_shop;

-- 添加今日测试订单数据
INSERT INTO order_info (order_no, user_id, phone, order_type, status, pick_up_no, total_amount, discount_amount, pay_amount, pay_method, remark, create_time, pay_time) VALUES 
('ORD20260512T001', 1, '13800000001', 'eat', 'completed', '1201', 55.00, 0.00, 55.00, 'wechat', '', NOW(), NOW()),
('ORD20260512T002', 2, '13800000002', 'takeaway', 'making', '1202', 24.00, 0.00, 24.00, 'wechat', '少糖少冰', NOW(), NOW()),
('ORD20260512T003', 3, '13800000003', 'eat', 'completed', '1203', 67.00, 10.00, 57.00, 'alipay', '', NOW(), NOW()),
('ORD20260512T004', 4, '13800000004', 'takeaway', 'pending', '1204', 26.00, 0.00, 26.00, NULL, '', NOW(), NULL),
('ORD20260512T005', 6, '13800000006', 'eat', 'making', '1205', 85.00, 15.00, 70.00, 'alipay', '', NOW(), NOW()),
('ORD20260512T006', 10, '13800000010', 'takeaway', 'completed', '1206', 92.00, 0.00, 92.00, 'wechat', '', NOW(), NOW());

-- 获取刚插入的订单ID
SET @order_id_1 = LAST_INSERT_ID();
SET @order_id_2 = @order_id_1 + 1;
SET @order_id_3 = @order_id_1 + 2;
SET @order_id_4 = @order_id_1 + 3;
SET @order_id_5 = @order_id_1 + 4;
SET @order_id_6 = @order_id_1 + 5;

-- 添加今日订单的商品明细
INSERT INTO order_item (order_id, order_no, goods_id, goods_name, goods_image, specs, toppings, price, quantity, create_time) VALUES 
(@order_id_1, 'ORD20260512T001', 2, '拿铁咖啡', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=latte%20coffee&image_size=square', '大杯 热饮 半糖', '', 30.00, 1, NOW()),
(@order_id_1, 'ORD20260512T001', 7, '可颂面包', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=croissant&image_size=square', '', '', 15.00, 1, NOW()),
(@order_id_1, 'ORD20260512T001', 5, '提拉米苏', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=tiramisu%20cake&image_size=square', '', '', 35.00, 1, NOW()),
(@order_id_2, 'ORD20260512T002', 8, '冰美式', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iced%20americano&image_size=square', '大杯 少冰', '', 24.00, 1, NOW()),
(@order_id_3, 'ORD20260512T003', 3, '焦糖玛奇朵', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=caramel%20macchiato&image_size=square', '中杯 热饮', '', 32.00, 1, NOW()),
(@order_id_3, 'ORD20260512T003', 5, '提拉米苏', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=tiramisu%20cake&image_size=square', '', '', 35.00, 1, NOW()),
(@order_id_4, 'ORD20260512T004', 9, '抹茶拿铁', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=matcha%20latte&image_size=square', '中杯 热饮 半糖', '', 26.00, 1, NOW()),
(@order_id_5, 'ORD20260512T005', 2, '拿铁咖啡', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=latte%20coffee&image_size=square', '大杯', '', 30.00, 2, NOW()),
(@order_id_5, 'ORD20260512T005', 5, '提拉米苏', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=tiramisu%20cake&image_size=square', '', '', 35.00, 1, NOW()),
(@order_id_6, 'ORD20260512T006', 2, '拿铁咖啡', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=latte%20coffee&image_size=square', '大杯', '', 30.00, 2, NOW()),
(@order_id_6, 'ORD20260512T006', 4, '燕麦拿铁', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=oat%20milk%20latte&image_size=square', '大杯', '', 33.00, 1, NOW());

SELECT '今日测试订单数据添加完成！' AS status;
