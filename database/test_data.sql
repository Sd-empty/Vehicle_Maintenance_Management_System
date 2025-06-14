-- 使用vehicle_maintenance数据库
USE vehicle_maintenance;

-- 插入测试用户数据
-- 密码统一为: password123 (实际存储时需要加密)
INSERT INTO users (username, password, real_name, phone, email, role) VALUES
('admin', '$2a$10$X/uMNuiis.fyO47cxbta.ecYJVMpBhzWO5Z5rN.lmz.LKdH4bIXV2', '系统管理员', '13800000000', 'admin@vehicle.com', 'ADMIN'),
('user1', '$2a$10$X/uMNuiis.fyO47cxbta.ecYJVMpBhzWO5Z5rN.lmz.LKdH4bIXV2', '张三', '13800000001', 'zhangsan@163.com', 'USER'),
('user2', '$2a$10$X/uMNuiis.fyO47cxbta.ecYJVMpBhzWO5Z5rN.lmz.LKdH4bIXV2', '李四', '13800000002', 'lisi@163.com', 'USER'),
('user3', '$2a$10$X/uMNuiis.fyO47cxbta.ecYJVMpBhzWO5Z5rN.lmz.LKdH4bIXV2', '王五', '13800000003', 'wangwu@163.com', 'USER'),
('mechanic1', '$2a$10$X/uMNuiis.fyO47cxbta.ecYJVMpBhzWO5Z5rN.lmz.LKdH4bIXV2', '赵师傅', '13900000001', 'zhao@vehicle.com', 'MECHANIC'),
('mechanic2', '$2a$10$X/uMNuiis.fyO47cxbta.ecYJVMpBhzWO5Z5rN.lmz.LKdH4bIXV2', '钱师傅', '13900000002', 'qian@vehicle.com', 'MECHANIC'),
('mechanic3', '$2a$10$X/uMNuiis.fyO47cxbta.ecYJVMpBhzWO5Z5rN.lmz.LKdH4bIXV2', '孙师傅', '13900000003', 'sun@vehicle.com', 'MECHANIC'),
('mechanic4', '$2a$10$X/uMNuiis.fyO47cxbta.ecYJVMpBhzWO5Z5rN.lmz.LKdH4bIXV2', '李师傅', '13900000004', 'li@vehicle.com', 'MECHANIC');

-- 插入维修人员详情
INSERT INTO mechanics (user_id, work_type, hourly_rate, status) VALUES
((SELECT id FROM users WHERE username = 'mechanic1'), '机修', 80.00, 'AVAILABLE'),
((SELECT id FROM users WHERE username = 'mechanic2'), '漆工', 100.00, 'AVAILABLE'),
((SELECT id FROM users WHERE username = 'mechanic3'), '焊工', 90.00, 'AVAILABLE'),
((SELECT id FROM users WHERE username = 'mechanic4'), '机修', 85.00, 'AVAILABLE');

-- 插入车辆信息
INSERT INTO vehicles (user_id, license_plate, brand, model, color, vin, engine_number, purchase_date) VALUES
((SELECT id FROM users WHERE username = 'user1'), '京A12345', '大众', '帕萨特', '黑色', 'WVWZZZ3CZJE000001', 'EA888-001', '2020-05-01'),
((SELECT id FROM users WHERE username = 'user1'), '京A54321', '丰田', '卡罗拉', '白色', 'JTDBR32E000000001', '2ZR-FE-001', '2019-03-15'),
((SELECT id FROM users WHERE username = 'user2'), '京B66666', '本田', '雅阁', '银色', 'JHMCM56000C000001', 'K24W-001', '2021-08-20'),
((SELECT id FROM users WHERE username = 'user3'), '京C88888', '奔驰', 'C200', '黑色', 'WDD2050911F000001', 'M274-001', '2022-01-10'),
((SELECT id FROM users WHERE username = 'user3'), '京C99999', '宝马', '320i', '蓝色', 'WBA8B9C50JZ000001', 'B48B20-001', '2021-11-25');

-- 插入维修工单（包含不同状态的工单）
INSERT INTO repair_orders (order_no, vehicle_id, user_id, description, status, estimated_hours, created_at) VALUES
('WO202401001', (SELECT id FROM vehicles WHERE license_plate = '京A12345'), 
 (SELECT id FROM users WHERE username = 'user1'), '发动机异响，需要检查', 'COMPLETED', 3.5, '2024-01-05 09:00:00'),
 
('WO202401002', (SELECT id FROM vehicles WHERE license_plate = '京B66666'), 
 (SELECT id FROM users WHERE username = 'user2'), '刹车片磨损严重，需要更换', 'IN_PROGRESS', 2.0, '2024-01-10 14:30:00'),
 
('WO202401003', (SELECT id FROM vehicles WHERE license_plate = '京C88888'), 
 (SELECT id FROM users WHERE username = 'user3'), '车身划痕，需要补漆', 'ASSIGNED', 4.0, '2024-01-15 10:00:00'),
 
('WO202401004', (SELECT id FROM vehicles WHERE license_plate = '京A54321'), 
 (SELECT id FROM users WHERE username = 'user1'), '定期保养，更换机油机滤', 'PENDING', 1.5, '2024-01-20 11:00:00'),
 
('WO202401005', (SELECT id FROM vehicles WHERE license_plate = '京C99999'), 
 (SELECT id FROM users WHERE username = 'user3'), '排气管损坏，需要焊接', 'COMPLETED', 2.5, '2024-01-08 15:00:00');

-- 为工单分配维修人员
INSERT INTO order_mechanics (order_id, mechanic_id, status, work_hours, labor_cost) VALUES
((SELECT id FROM repair_orders WHERE order_no = 'WO202401001'), 
 (SELECT id FROM mechanics WHERE work_type = '机修' LIMIT 1), 'COMPLETED', 3.5, 280.00),
 
((SELECT id FROM repair_orders WHERE order_no = 'WO202401002'), 
 (SELECT id FROM mechanics WHERE work_type = '机修' AND status = 'AVAILABLE' LIMIT 1 OFFSET 1), 'ACCEPTED', 1.5, 0.00),
 
((SELECT id FROM repair_orders WHERE order_no = 'WO202401003'), 
 (SELECT id FROM mechanics WHERE work_type = '漆工'), 'ASSIGNED', 0.0, 0.00),
 
((SELECT id FROM repair_orders WHERE order_no = 'WO202401005'), 
 (SELECT id FROM mechanics WHERE work_type = '焊工'), 'COMPLETED', 2.5, 225.00);

-- 更新维修人员状态
UPDATE mechanics SET status = 'BUSY' 
WHERE id IN (
    SELECT mechanic_id FROM order_mechanics 
    WHERE status IN ('ASSIGNED', 'ACCEPTED')
);

-- 插入材料消耗记录
INSERT INTO material_records (order_id, mechanic_id, material_name, quantity, unit, unit_price, total_price) VALUES
((SELECT id FROM repair_orders WHERE order_no = 'WO202401001'), 
 (SELECT mechanic_id FROM order_mechanics WHERE order_id = (SELECT id FROM repair_orders WHERE order_no = 'WO202401001')),
 '火花塞', 4, '个', 50.00, 200.00),
 
((SELECT id FROM repair_orders WHERE order_no = 'WO202401001'), 
 (SELECT mechanic_id FROM order_mechanics WHERE order_id = (SELECT id FROM repair_orders WHERE order_no = 'WO202401001')),
 '点火线圈', 1, '个', 300.00, 300.00),
 
((SELECT id FROM repair_orders WHERE order_no = 'WO202401002'), 
 (SELECT mechanic_id FROM order_mechanics WHERE order_id = (SELECT id FROM repair_orders WHERE order_no = 'WO202401002')),
 '刹车片', 4, '片', 150.00, 600.00),
 
((SELECT id FROM repair_orders WHERE order_no = 'WO202401005'), 
 (SELECT mechanic_id FROM order_mechanics WHERE order_id = (SELECT id FROM repair_orders WHERE order_no = 'WO202401005')),
 '焊条', 10, '根', 5.00, 50.00);

-- 插入维修进度记录
INSERT INTO repair_progress (order_id, mechanic_id, progress_description, progress_percentage) VALUES
((SELECT id FROM repair_orders WHERE order_no = 'WO202401001'), 
 (SELECT mechanic_id FROM order_mechanics WHERE order_id = (SELECT id FROM repair_orders WHERE order_no = 'WO202401001')),
 '已完成故障诊断，确认为点火系统问题', 30),
 
((SELECT id FROM repair_orders WHERE order_no = 'WO202401001'), 
 (SELECT mechanic_id FROM order_mechanics WHERE order_id = (SELECT id FROM repair_orders WHERE order_no = 'WO202401001')),
 '已更换火花塞和点火线圈，故障排除', 100),
 
((SELECT id FROM repair_orders WHERE order_no = 'WO202401002'), 
 (SELECT mechanic_id FROM order_mechanics WHERE order_id = (SELECT id FROM repair_orders WHERE order_no = 'WO202401002')),
 '已拆卸刹车系统，准备更换刹车片', 50);

-- 更新已完成工单的费用信息
UPDATE repair_orders 
SET labor_cost = 280.00, 
    material_cost = 500.00, 
    total_cost = 780.00,
    actual_hours = 3.5,
    started_at = '2024-01-05 09:30:00',
    completed_at = '2024-01-05 13:00:00'
WHERE order_no = 'WO202401001';

UPDATE repair_orders 
SET labor_cost = 225.00, 
    material_cost = 50.00, 
    total_cost = 275.00,
    actual_hours = 2.5,
    started_at = '2024-01-08 15:30:00',
    completed_at = '2024-01-08 18:00:00'
WHERE order_no = 'WO202401005';

-- 插入用户反馈
INSERT INTO user_feedback (order_id, user_id, rating, comment, feedback_type) VALUES
((SELECT id FROM repair_orders WHERE order_no = 'WO202401001'), 
 (SELECT id FROM users WHERE username = 'user1'), 
 5, '维修师傅很专业，问题解决得很彻底', 'PRAISE'),
 
((SELECT id FROM repair_orders WHERE order_no = 'WO202401005'), 
 (SELECT id FROM users WHERE username = 'user3'), 
 4, '焊接质量不错，就是等待时间有点长', 'SUGGESTION');

-- 更新维修人员的累计工时和收入
UPDATE mechanics m
SET total_hours = (
    SELECT SUM(om.work_hours) 
    FROM order_mechanics om 
    WHERE om.mechanic_id = m.id AND om.status = 'COMPLETED'
),
total_income = (
    SELECT SUM(om.labor_cost) 
    FROM order_mechanics om 
    WHERE om.mechanic_id = m.id AND om.status = 'COMPLETED'
)
WHERE id IN (
    SELECT DISTINCT mechanic_id 
    FROM order_mechanics 
    WHERE status = 'COMPLETED'
);

-- 输出测试账号信息
SELECT '=== 测试账号信息 ===' AS info;
SELECT '所有账号的密码都是: password123' AS password_info;
SELECT '管理员账号: admin' AS admin_info;
SELECT '普通用户账号: user1, user2, user3' AS user_info;
SELECT '维修人员账号: mechanic1(机修), mechanic2(漆工), mechanic3(焊工), mechanic4(机修)' AS mechanic_info; 