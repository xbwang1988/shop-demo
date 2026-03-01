-- shop_demo 初始化测试数据
USE shop_demo;

-- 管理员账号 (密码: admin123, BCrypt加密)
INSERT INTO t_user (username, password, nickname, phone, email, role, status) VALUES
('admin', '$2a$10$N.ZOn9G6W3thhlJODKL04eHdOf7uk2Kl0lcnJhHTpYbXCw9sMPhqG', '管理员', '13800000000', 'admin@shop.com', 1, 1);

-- 测试用户 (密码: user123)
INSERT INTO t_user (username, password, nickname, phone, email, role, status) VALUES
('testuser', '$2a$10$N.ZOn9G6W3thhlJODKL04eHdOf7uk2Kl0lcnJhHTpYbXCw9sMPhqG', '测试用户', '13800000001', 'test@shop.com', 0, 1);

-- 用户地址
INSERT INTO t_user_address (user_id, receiver_name, receiver_phone, province, city, district, detail_address, is_default) VALUES
(2, '张三', '13800000001', '浙江省', '杭州市', '西湖区', '文三路 123 号', 1),
(2, '李四', '13800000002', '浙江省', '杭州市', '余杭区', '未来科技城 456 号', 0);

-- 商品分类
INSERT INTO t_category (name, parent_id, level, sort, status) VALUES
('手机数码', 0, 1, 1, 1),
('电脑办公', 0, 1, 2, 1),
('家用电器', 0, 1, 3, 1),
('服装鞋帽', 0, 1, 4, 1);

INSERT INTO t_category (name, parent_id, level, sort, status) VALUES
('手机', 1, 2, 1, 1),
('耳机', 1, 2, 2, 1),
('笔记本', 2, 2, 1, 1),
('台式机', 2, 2, 2, 1),
('冰箱', 3, 2, 1, 1),
('洗衣机', 3, 2, 2, 1),
('男装', 4, 2, 1, 1),
('女装', 4, 2, 2, 1);

-- 商品
INSERT INTO t_product (name, category_id, brand, main_image, description, price, stock, sales, status) VALUES
('iPhone 15 Pro Max 256GB', 5, 'Apple', '/uploads/iphone15.jpg', 'Apple iPhone 15 Pro Max，A17 Pro 芯片，钛金属设计', 9999.00, 100, 50, 1),
('华为 Mate 60 Pro 256GB', 5, '华为', '/uploads/mate60.jpg', '华为 Mate 60 Pro，麒麟芯片，卫星通话', 6999.00, 200, 80, 1),
('小米 14 Pro 512GB', 5, '小米', '/uploads/mi14.jpg', '小米 14 Pro，骁龙 8 Gen3，徕卡影像', 4999.00, 300, 120, 1),
('AirPods Pro 2', 6, 'Apple', '/uploads/airpods.jpg', 'AirPods Pro 第二代，主动降噪，USB-C', 1799.00, 500, 200, 1),
('MacBook Pro 14 M3 Pro', 7, 'Apple', '/uploads/macbook.jpg', 'MacBook Pro 14 英寸，M3 Pro 芯片，18GB 内存', 14999.00, 50, 30, 1),
('联想 ThinkPad X1 Carbon', 7, '联想', '/uploads/thinkpad.jpg', 'ThinkPad X1 Carbon Gen 11，i7-1365U', 9999.00, 80, 40, 1),
('海尔冰箱 BCD-470', 9, '海尔', '/uploads/haier.jpg', '海尔 470L 十字对开门冰箱', 3999.00, 60, 25, 1),
('海尔洗衣机 EG100', 10, '海尔', '/uploads/washer.jpg', '海尔 10KG 滚筒洗衣机', 2999.00, 100, 45, 1);

-- 商品SKU
INSERT INTO t_product_sku (product_id, sku_name, attrs, price, stock) VALUES
(1, 'iPhone 15 Pro Max 原色钛金属 256GB', '{"颜色":"原色钛金属","存储":"256GB"}', 9999.00, 30),
(1, 'iPhone 15 Pro Max 蓝色钛金属 256GB', '{"颜色":"蓝色钛金属","存储":"256GB"}', 9999.00, 30),
(1, 'iPhone 15 Pro Max 原色钛金属 512GB', '{"颜色":"原色钛金属","存储":"512GB"}', 11999.00, 20),
(1, 'iPhone 15 Pro Max 原色钛金属 1TB', '{"颜色":"原色钛金属","存储":"1TB"}', 13999.00, 20),
(2, '华为 Mate 60 Pro 雅丹黑 256GB', '{"颜色":"雅丹黑","存储":"256GB"}', 6999.00, 100),
(2, '华为 Mate 60 Pro 雅川青 256GB', '{"颜色":"雅川青","存储":"256GB"}', 6999.00, 100),
(3, '小米 14 Pro 黑色 512GB', '{"颜色":"黑色","存储":"512GB"}', 4999.00, 150),
(3, '小米 14 Pro 白色 512GB', '{"颜色":"白色","存储":"512GB"}', 4999.00, 150),
(4, 'AirPods Pro 2 USB-C', '{"接口":"USB-C"}', 1799.00, 500),
(5, 'MacBook Pro 14 M3 Pro 深空黑', '{"颜色":"深空黑","芯片":"M3 Pro"}', 14999.00, 25),
(5, 'MacBook Pro 14 M3 Pro 银色', '{"颜色":"银色","芯片":"M3 Pro"}', 14999.00, 25),
(6, 'ThinkPad X1 Carbon i7 16GB', '{"处理器":"i7","内存":"16GB"}', 9999.00, 40),
(6, 'ThinkPad X1 Carbon i7 32GB', '{"处理器":"i7","内存":"32GB"}', 11999.00, 40),
(7, '海尔冰箱 BCD-470 白色', '{"颜色":"白色"}', 3999.00, 60),
(8, '海尔洗衣机 EG100 银色', '{"颜色":"银色"}', 2999.00, 100);
