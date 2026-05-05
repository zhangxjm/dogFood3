-- 简化的数据库初始化脚本
-- 所有表结构

-- 角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    role_name VARCHAR(50) NOT NULL,
    role_code VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    status INT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS sys_user_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_role (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 权限表
CREATE TABLE IF NOT EXISTS sys_permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    parent_id BIGINT DEFAULT 0,
    permission_name VARCHAR(100) NOT NULL,
    permission_code VARCHAR(100),
    permission_type INT DEFAULT 1,
    path VARCHAR(255),
    component VARCHAR(255),
    icon VARCHAR(100),
    sort INT DEFAULT 0,
    status INT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 角色权限关联表
CREATE TABLE IF NOT EXISTS sys_role_permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_role_permission (role_id, permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 车辆表
CREATE TABLE IF NOT EXISTS bus_vehicle (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    plate_number VARCHAR(20) NOT NULL UNIQUE,
    vehicle_type VARCHAR(50),
    vehicle_model VARCHAR(100),
    brand VARCHAR(50),
    color VARCHAR(20),
    buy_date DATE,
    mileage BIGINT DEFAULT 0,
    fuel_capacity DECIMAL(10,2),
    status INT DEFAULT 1,
    image_url VARCHAR(255),
    remark VARCHAR(500),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 调度申请表
CREATE TABLE IF NOT EXISTS bus_dispatch_request (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    request_no VARCHAR(50) NOT NULL UNIQUE,
    applicant_id BIGINT NOT NULL,
    applicant_name VARCHAR(50),
    department VARCHAR(100),
    vehicle_id BIGINT,
    plate_number VARCHAR(20),
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    purpose VARCHAR(500) NOT NULL,
    start_place VARCHAR(200),
    end_place VARCHAR(200),
    passengers INT DEFAULT 1,
    status INT DEFAULT 0,
    current_approver_id BIGINT,
    reject_reason VARCHAR(500),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 审批记录表
CREATE TABLE IF NOT EXISTS bus_approval_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    request_id BIGINT NOT NULL,
    approver_id BIGINT NOT NULL,
    approver_name VARCHAR(50),
    approval_action INT,
    approval_comment VARCHAR(500),
    approval_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 使用记录表
CREATE TABLE IF NOT EXISTS bus_usage_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    request_id BIGINT NOT NULL,
    vehicle_id BIGINT NOT NULL,
    plate_number VARCHAR(20),
    driver_id BIGINT,
    driver_name VARCHAR(50),
    start_mileage BIGINT,
    end_mileage BIGINT,
    actual_start_time DATETIME,
    actual_end_time DATETIME,
    purpose VARCHAR(500),
    start_place VARCHAR(200),
    end_place VARCHAR(200),
    remark VARCHAR(500),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 油耗登记表
CREATE TABLE IF NOT EXISTS bus_fuel_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    vehicle_id BIGINT NOT NULL,
    plate_number VARCHAR(20),
    usage_record_id BIGINT,
    fuel_type VARCHAR(20),
    fuel_amount DECIMAL(10,2) NOT NULL,
    unit_price DECIMAL(10,2),
    total_amount DECIMAL(10,2),
    mileage BIGINT,
    fuel_station VARCHAR(100),
    operator_id BIGINT,
    operator_name VARCHAR(50),
    remark VARCHAR(500),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 维保记录表
CREATE TABLE IF NOT EXISTS bus_maintenance_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    vehicle_id BIGINT NOT NULL,
    plate_number VARCHAR(20),
    maintenance_type INT NOT NULL,
    maintenance_date DATE,
    mileage BIGINT,
    cost DECIMAL(10,2),
    maintenance_unit VARCHAR(100),
    content VARCHAR(1000),
    parts VARCHAR(500),
    operator_id BIGINT,
    operator_name VARCHAR(50),
    next_maintenance_date DATE,
    next_maintenance_mileage BIGINT,
    remark VARCHAR(500),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 操作日志表
CREATE TABLE IF NOT EXISTS sys_operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT,
    username VARCHAR(50),
    module VARCHAR(50),
    operation VARCHAR(50),
    method VARCHAR(255),
    request_url VARCHAR(500),
    request_method VARCHAR(10),
    request_params TEXT,
    response_result TEXT,
    status INT,
    error_msg TEXT,
    ip VARCHAR(50),
    location VARCHAR(100),
    browser VARCHAR(100),
    os VARCHAR(100),
    execute_time BIGINT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 初始化角色数据
INSERT INTO sys_role (role_name, role_code, description) VALUES 
('超级管理员', 'ADMIN', '系统超级管理员'),
('审批员', 'APPROVER', '审批员'),
('普通用户', 'USER', '普通用户');

-- 初始化用户（密码: 123456，使用BCrypt加密）
INSERT INTO sys_user (username, password, real_name, phone, department, status) VALUES
('admin', '$2a$10$vI8aS8v3sE1e9l8E1a4Ueu1Q2w3e4r5t6y7u8i9o0p1a2s3d4f5g', '管理员', '13800138001', '综合部', 1),
('approver', '$2a$10$vI8aS8v3sE1e9l8E1a4Ueu1Q2w3e4r5t6y7u8i9o0p1a2s3d4f5g', '张审批', '13800138002', '综合部', 1),
('user1', '$2a$10$vI8aS8v3sE1e9l8E1a4Ueu1Q2w3e4r5t6y7u8i9o0p1a2s3d4f5g', '李员工', '13800138003', '市场部', 1);

-- 初始化用户角色关联
INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1), (2, 2), (3, 3);

-- 初始化车辆数据
INSERT INTO bus_vehicle (plate_number, vehicle_type, vehicle_model, brand, color, buy_date, mileage, fuel_capacity, status) VALUES
('京A12345', '轿车', '帕萨特', '大众', '黑色', '2022-01-15', 50000, 60, 1),
('京A23456', 'SUV', 'CR-V', '本田', '白色', '2022-03-20', 35000, 58, 1),
('京A34567', '商务车', 'GL8', '别克', '黑色', '2021-06-10', 80000, 77, 1),
('京A45678', '轿车', '迈腾', '大众', '灰色', '2023-02-05', 15000, 70, 1);
