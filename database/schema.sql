-- 创建数据库
CREATE DATABASE IF NOT EXISTS vehicle_maintenance DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE vehicle_maintenance;

-- 用户表
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '联系电话',
    email VARCHAR(100) COMMENT '邮箱',
    role VARCHAR(20) NOT NULL COMMENT '角色：USER/MECHANIC/ADMIN',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_role (role)
) COMMENT='用户表';

-- 维修人员详情表
CREATE TABLE mechanics (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT UNIQUE NOT NULL COMMENT '关联用户ID',
    work_type VARCHAR(50) NOT NULL COMMENT '工种：漆工/焊工/机修等',
    hourly_rate DECIMAL(10,2) NOT NULL COMMENT '时薪',
    status VARCHAR(20) DEFAULT 'AVAILABLE' COMMENT '状态：AVAILABLE/BUSY',
    total_hours DECIMAL(10,2) DEFAULT 0 COMMENT '累计工时',
    total_income DECIMAL(10,2) DEFAULT 0 COMMENT '累计收入',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_work_type (work_type),
    INDEX idx_status (status)
) COMMENT='维修人员详情表';

-- 车辆信息表
CREATE TABLE vehicles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '车主ID',
    license_plate VARCHAR(20) UNIQUE NOT NULL COMMENT '车牌号',
    brand VARCHAR(50) NOT NULL COMMENT '品牌',
    model VARCHAR(50) NOT NULL COMMENT '型号',
    color VARCHAR(20) COMMENT '颜色',
    vin VARCHAR(50) COMMENT '车架号',
    engine_number VARCHAR(50) COMMENT '发动机号',
    purchase_date DATE COMMENT '购买日期',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_license_plate (license_plate),
    INDEX idx_user_id (user_id)
) COMMENT='车辆信息表';

-- 维修工单表
CREATE TABLE repair_orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(50) UNIQUE NOT NULL COMMENT '工单编号',
    vehicle_id BIGINT NOT NULL COMMENT '车辆ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    description TEXT NOT NULL COMMENT '故障描述',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING/ASSIGNED/IN_PROGRESS/COMPLETED/CANCELLED',
    total_cost DECIMAL(10,2) DEFAULT 0 COMMENT '总费用',
    labor_cost DECIMAL(10,2) DEFAULT 0 COMMENT '工时费',
    material_cost DECIMAL(10,2) DEFAULT 0 COMMENT '材料费',
    estimated_hours DECIMAL(5,2) COMMENT '预计工时',
    actual_hours DECIMAL(5,2) COMMENT '实际工时',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    assigned_at TIMESTAMP NULL COMMENT '分配时间',
    started_at TIMESTAMP NULL COMMENT '开始时间',
    completed_at TIMESTAMP NULL COMMENT '完成时间',
    FOREIGN KEY (vehicle_id) REFERENCES vehicles(id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_order_no (order_no),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
) COMMENT='维修工单表';

-- 工单-维修人员关联表
CREATE TABLE order_mechanics (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL COMMENT '工单ID',
    mechanic_id BIGINT NOT NULL COMMENT '维修人员ID',
    assigned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '分配时间',
    status VARCHAR(20) DEFAULT 'ASSIGNED' COMMENT '状态：ASSIGNED/ACCEPTED/REJECTED/COMPLETED',
    work_hours DECIMAL(5,2) DEFAULT 0 COMMENT '工作时数',
    labor_cost DECIMAL(10,2) DEFAULT 0 COMMENT '工时费',
    FOREIGN KEY (order_id) REFERENCES repair_orders(id) ON DELETE CASCADE,
    FOREIGN KEY (mechanic_id) REFERENCES mechanics(id),
    UNIQUE KEY uk_order_mechanic (order_id, mechanic_id),
    INDEX idx_mechanic_id (mechanic_id)
) COMMENT='工单-维修人员关联表';

-- 材料消耗记录表
CREATE TABLE material_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL COMMENT '工单ID',
    mechanic_id BIGINT NOT NULL COMMENT '记录人员ID',
    material_name VARCHAR(100) NOT NULL COMMENT '材料名称',
    quantity DECIMAL(10,2) NOT NULL COMMENT '数量',
    unit VARCHAR(20) NOT NULL COMMENT '单位',
    unit_price DECIMAL(10,2) NOT NULL COMMENT '单价',
    total_price DECIMAL(10,2) NOT NULL COMMENT '总价',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES repair_orders(id) ON DELETE CASCADE,
    FOREIGN KEY (mechanic_id) REFERENCES mechanics(id),
    INDEX idx_order_id (order_id)
) COMMENT='材料消耗记录表';

-- 维修进度记录表
CREATE TABLE repair_progress (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL COMMENT '工单ID',
    mechanic_id BIGINT NOT NULL COMMENT '维修人员ID',
    progress_description TEXT NOT NULL COMMENT '进度描述',
    progress_percentage INT DEFAULT 0 COMMENT '完成百分比',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES repair_orders(id) ON DELETE CASCADE,
    FOREIGN KEY (mechanic_id) REFERENCES mechanics(id),
    INDEX idx_order_id (order_id)
) COMMENT='维修进度记录表';

-- 用户反馈表
CREATE TABLE user_feedback (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL COMMENT '工单ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    rating INT NOT NULL COMMENT '评分：1-5',
    comment TEXT COMMENT '评价内容',
    feedback_type VARCHAR(20) COMMENT '反馈类型：PRAISE/COMPLAINT/SUGGESTION',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES repair_orders(id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_order_id (order_id),
    INDEX idx_rating (rating)
) COMMENT='用户反馈表';

-- 操作日志表（用于数据回溯）
CREATE TABLE operation_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '操作用户ID',
    operation_type VARCHAR(50) NOT NULL COMMENT '操作类型',
    target_table VARCHAR(50) NOT NULL COMMENT '目标表',
    target_id BIGINT NOT NULL COMMENT '目标记录ID',
    old_value JSON COMMENT '旧值',
    new_value JSON COMMENT '新值',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_target (target_table, target_id),
    INDEX idx_created_at (created_at)
) COMMENT='操作日志表';

-- 创建触发器：工单完成时自动计算费用
DELIMITER $$
CREATE TRIGGER calculate_order_cost 
BEFORE UPDATE ON repair_orders
FOR EACH ROW
BEGIN
    IF NEW.status = 'COMPLETED' AND OLD.status != 'COMPLETED' THEN
        -- 计算工时费
        SET NEW.labor_cost = (
            SELECT IFNULL(SUM(om.work_hours * m.hourly_rate), 0)
            FROM order_mechanics om
            JOIN mechanics m ON om.mechanic_id = m.id
            WHERE om.order_id = NEW.id
        );
        
        -- 计算材料费
        SET NEW.material_cost = (
            SELECT IFNULL(SUM(total_price), 0)
            FROM material_records
            WHERE order_id = NEW.id
        );
        
        -- 计算总费用
        SET NEW.total_cost = NEW.labor_cost + NEW.material_cost;
        
        -- 设置完成时间
        SET NEW.completed_at = NOW();
    END IF;
END$$
DELIMITER ;

-- 创建存储过程：批量计算月度工时费
DELIMITER $$
CREATE PROCEDURE calculate_monthly_income(IN year_month VARCHAR(7))
BEGIN
    DECLARE done INT DEFAULT FALSE;
    DECLARE mechanic_id BIGINT;
    DECLARE total_hours DECIMAL(10,2);
    DECLARE total_income DECIMAL(10,2);
    
    DECLARE cur CURSOR FOR 
        SELECT m.id, 
               SUM(om.work_hours) as hours,
               SUM(om.work_hours * m.hourly_rate) as income
        FROM mechanics m
        JOIN order_mechanics om ON m.id = om.mechanic_id
        JOIN repair_orders ro ON om.order_id = ro.id
        WHERE DATE_FORMAT(ro.completed_at, '%Y-%m') = year_month
        AND ro.status = 'COMPLETED'
        GROUP BY m.id;
    
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = TRUE;
    
    OPEN cur;
    
    read_loop: LOOP
        FETCH cur INTO mechanic_id, total_hours, total_income;
        IF done THEN
            LEAVE read_loop;
        END IF;
        
        -- 更新维修人员的累计工时和收入
        UPDATE mechanics 
        SET total_hours = total_hours + IFNULL(total_hours, 0),
            total_income = total_income + IFNULL(total_income, 0)
        WHERE id = mechanic_id;
    END LOOP;
    
    CLOSE cur;
END$$
DELIMITER ; 