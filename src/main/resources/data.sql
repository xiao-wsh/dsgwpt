-- 初始化商品数据（默认用户 admin/123456 由 DataInitializer 自动创建）
INSERT INTO t_product (name, description, price, stock, category, image_url, status, created_at, updated_at, deleted)
VALUES
('机械键盘 RGB 青轴', '87 键热插拔机械键盘，RGB 背光，青轴手感，适合办公与游戏', 299.00, 150, '电子产品', '/images/keyboard.jpg', 'ON_SALE', NOW(), NOW(), false),
('无线蓝牙耳机 Pro', '主动降噪，续航 30 小时，IPX5 防水，Hi-Fi 音质', 459.00, 200, '电子产品', '/images/earphone.jpg', 'ON_SALE', NOW(), NOW(), false),
('27 英寸 4K 显示器', 'IPS 面板，100% sRGB，Type-C 65W 反向充电，升降旋转支架', 2199.00, 80, '电子产品', '/images/monitor.jpg', 'ON_SALE', NOW(), NOW(), false),
('人体工学办公椅', '网布透气靠背，4D 扶手，可躺 135°，腰部支撑可调', 1299.00, 45, '办公家具', '/images/chair.jpg', 'ON_SALE', NOW(), NOW(), false),
('Java 编程思想（第5版）', '经典 Java 入门书籍，涵盖 Java 17 新特性，从入门到精通', 89.00, 300, '图书', '/images/java-book.jpg', 'ON_SALE', NOW(), NOW(), false),
('不锈钢保温杯 500ml', '316 不锈钢内胆，12 小时保温，真空断热技术', 79.00, 500, '生活用品', '/images/cup.jpg', 'ON_SALE', NOW(), NOW(), false),
('Type-C 扩展坞 12合1', '双 HDMI+DP 三显输出，千兆网口，SD/TF 卡槽，USB 3.0*4', 259.00, 120, '电子产品', '/images/dock.jpg', 'ON_SALE', NOW(), NOW(), false),
('纯棉 T 恤 男士圆领', '100% 新疆长绒棉，宽松版型，不掉色不起球', 69.00, 800, '服装', '/images/tshirt.jpg', 'ON_SALE', NOW(), NOW(), false),
('便携式蓝牙音箱', 'IP67 防水防尘，20 小时续航，TWS 串联立体声', 199.00, 90, '电子产品', '/images/speaker.jpg', 'ON_SALE', NOW(), NOW(), false),
('全自动速开帐篷 3-4人', '双层防雨，UPF50+ 防晒，一撑即开，含防潮垫', 359.00, 60, '户外运动', '/images/tent.jpg', 'ON_SALE', NOW(), NOW(), false),
('电动牙刷 声波式', 'IPX7 防水，5 种清洁模式，智能计时，续航 60 天', 149.00, 250, '个人护理', '/images/toothbrush.jpg', 'ON_SALE', NOW(), NOW(), false),
('空气炸锅 5.5L 大容量', '360° 热风循环，无油健康烹饪，8 大智能菜单', 329.00, 100, '厨房家电', '/images/airfryer.jpg', 'ON_SALE', NOW(), NOW(), false);
