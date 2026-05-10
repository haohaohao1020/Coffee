USE coffee_shop;

UPDATE category SET icon = '🔥' WHERE id = 1;
UPDATE category SET icon = '☕' WHERE id = 2;
UPDATE category SET icon = '✨' WHERE id = 3;
UPDATE category SET icon = '🥛' WHERE id = 4;
UPDATE category SET icon = '🍰' WHERE id = 5;
UPDATE category SET icon = '🥐' WHERE id = 6;

SELECT 'Categories updated!' AS status;

SELECT '--- Store ---';
SELECT id, name, logo, business_hours, address, phone, announcement FROM store;

SELECT '--- Categories ---';
SELECT id, name, icon, sort, status FROM category;

SELECT '--- Goods ---';
SELECT id, name, category_id, image, price, is_hot, is_new, status, sales, stock FROM goods;
