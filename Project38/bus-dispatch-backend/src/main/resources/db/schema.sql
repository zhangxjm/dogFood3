-- 创建数据库
CREATE DATABASE IF NOT EXISTS bus_dispatch DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE bus_dispatch;

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    department VARCHAR(100) COMMENT '部门',
    status INT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    description VARCHAR(255) COMMENT '描述',
    status INT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS sys_user_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_role (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 权限表
CREATE TABLE IF NOT EXISTS sys_permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '权限ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父权限ID',
    permission_name VARCHAR(100) NOT NULL COMMENT '权限名称',
    permission_code VARCHAR(100) COMMENT '权限编码',
    permission_type INT DEFAULT 1 COMMENT '权限类型：1菜单 2按钮',
    path VARCHAR(255) COMMENT '路由路径',
    component VARCHAR(255) COMMENT '组件路径',
    icon VARCHAR(100) COMMENT '图标',
    sort INT DEFAULT 0 COMMENT '排序',
    status INT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- 角色权限关联表
CREATE TABLE IF NOT EXISTS sys_role_permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    role_id BIGINT NOT NULL COMMENT '角色ID',
    permission_id BIGINT NOT NULL COMMENT '权限ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_role_permission (role_id, permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- 车辆表
CREATE TABLE IF NOT EXISTS bus_vehicle (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '车辆ID',
    plate_number VARCHAR(20) NOT NULL UNIQUE COMMENT '车牌号',
    vehicle_type VARCHAR(50) COMMENT '车辆类型',
    vehicle_model VARCHAR(100) COMMENT '车辆型号',
    brand VARCHAR(50) COMMENT '品牌',
    color VARCHAR(20) COMMENT '颜色',
    buy_date DATE COMMENT '购买日期',
    mileage BIGINT DEFAULT 0 COMMENT '里程数(公里)',
    fuel_capacity DECIMAL(10,2) COMMENT '油箱容量(L)',
    status INT DEFAULT 1 COMMENT '状态：0维修中 1空闲 2使用中',
    image_url VARCHAR(255) COMMENT '车辆图片',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车辆表';

-- 调度申请表
CREATE TABLE IF NOT EXISTS bus_dispatch_request (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '申请ID',
    request_no VARCHAR(50) NOT NULL UNIQUE COMMENT '申请单号',
    applicant_id BIGINT NOT NULL COMMENT '申请人ID',
    applicant_name VARCHAR(50) COMMENT '申请人姓名',
    department VARCHAR(100) COMMENT '申请部门',
    vehicle_id BIGINT COMMENT '申请车辆ID',
    plate_number VARCHAR(20) COMMENT '车牌号',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    purpose VARCHAR(500) NOT NULL COMMENT '用车目的',
    start_place VARCHAR(200) COMMENT '出发地点',
    end_place VARCHAR(200) COMMENT '目的地',
    passengers INT DEFAULT 1 COMMENT '乘车人数',
    status INT DEFAULT 0 COMMENT '状态：0待提交 1待审批 2审批通过 3审批驳回 4已完成 5已取消',
    current_approver_id BIGINT COMMENT '当前审批人ID',
    reject_reason VARCHAR(500) COMMENT '驳回原因',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='调度申请表';

-- 审批记录表
CREATE TABLE IF NOT EXISTS bus_approval_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    request_id BIGINT NOT NULL COMMENT '申请ID',
    approver_id BIGINT NOT NULL COMMENT '审批人ID',
    approver_name VARCHAR(50) COMMENT '审批人姓名',
    approval_action INT COMMENT '审批动作：1通过 2驳回',
    approval_comment VARCHAR(500) COMMENT '审批意见',
    approval_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '审批时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批记录表';

-- 使用记录表
CREATE TABLE IF NOT EXISTS bus_usage_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    request_id BIGINT NOT NULL COMMENT '申请ID',
    vehicle_id BIGINT NOT NULL COMMENT '车辆ID',
    plate_number VARCHAR(20) COMMENT '车牌号',
    driver_id BIGINT COMMENT '驾驶员ID',
    driver_name VARCHAR(50) COMMENT '驾驶员姓名',
    start_mileage BIGINT COMMENT '开始里程(公里)',
    end_mileage BIGINT COMMENT '结束里程(公里)',
    actual_start_time DATETIME COMMENT '实际开始时间',
    actual_end_time DATETIME COMMENT '实际结束时间',
    purpose VARCHAR(500) COMMENT '用车目的',
    start_place VARCHAR(200) COMMENT '出发地点',
    end_place VARCHAR(200) COMMENT '目的地',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='使用记录表';

-- 油耗登记表
CREATE TABLE IF NOT EXISTS bus_fuel_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    vehicle_id BIGINT NOT NULL COMMENT '车辆ID',
    plate_number VARCHAR(20) COMMENT '车牌号',
    usage_record_id BIGINT COMMENT '使用记录ID',
    fuel_type VARCHAR(20) COMMENT '燃料类型',
    fuel_amount DECIMAL(10,2) NOT NULL COMMENT '加油量(L)',
    unit_price DECIMAL(10,2) COMMENT '单价(元/L)',
    total_amount DECIMAL(10,2) COMMENT '总金额(元)',
    mileage BIGINT COMMENT '当前里程(公里)',
    fuel_station VARCHAR(100) COMMENT '加油站',
    operator_id BIGINT COMMENT '操作人ID',
    operator_name VARCHAR(50) COMMENT '操作人姓名',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='油耗登记表';

-- 维保记录表
CREATE TABLE IF NOT EXISTS bus_maintenance_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    vehicle_id BIGINT NOT NULL COMMENT '车辆ID',
    plate_number VARCHAR(20) COMMENT '车牌号',
    maintenance_type INT NOT NULL COMMENT '维保类型：1保养 2维修',
    maintenance_date DATE COMMENT '维保日期',
    mileage BIGINT COMMENT '当前里程(公里)',
    cost DECIMAL(10,2) COMMENT '费用(元)',
    maintenance_unit VARCHAR(100) COMMENT '维保单位',
    content VARCHAR(1000) COMMENT '维保内容',
    parts VARCHAR(500) COMMENT '更换配件',
    operator_id BIGINT COMMENT '操作人ID',
    operator_name VARCHAR(50) COMMENT '操作人姓名',
    next_maintenance_date DATE COMMENT '下次保养日期',
    next_maintenance_mileage BIGINT COMMENT '下次保养里程',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维保记录表';

-- 操作日志表
CREATE TABLE IF NOT EXISTS sys_operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    user_id BIGINT COMMENT '用户ID',
    username VARCHAR(50) COMMENT '用户名',
    module VARCHAR(50) COMMENT '模块',
    operation VARCHAR(50) COMMENT '操作',
    method VARCHAR(255) COMMENT '方法',
    request_url VARCHAR(500) COMMENT '请求URL',
    request_method VARCHAR(10) COMMENT '请求方式',
    request_params TEXT COMMENT '请求参数',
    response_result TEXT COMMENT '响应结果',
    status INT COMMENT '状态：0失败 1成功',
    error_msg TEXT COMMENT '错误信息',
    ip VARCHAR(50) COMMENT 'IP地址',
    location VARCHAR(100) COMMENT '地点',
    browser VARCHAR(100) COMMENT '浏览器',
    os VARCHAR(100) COMMENT '操作系统',
    execute_time BIGINT COMMENT '执行时间(ms)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 初始化角色数据
INSERT INTO sys_role (role_name, role_code, description) VALUES 
('超级管理员', 'ADMIN', '系统超级管理员，拥有所有权限'),
('审批员', 'APPROVER', '审批员，负责审批调度申请'),
('普通用户', 'USER', '普通用户，可以申请用车');

-- 初始化权限数据
INSERT INTO sys_permission (parent_id, permission_name, permission_code, permission_type, path, component, icon, sort) VALUES
-- 车辆管理
(0, '车辆管理', 'vehicle', 1, '/vehicle', 'Layout', 'car', 1),
(1, '车辆列表', 'vehicle:list', 1, '/vehicle/list', 'vehicle/index', 'list', 1),
(1, '新增车辆', 'vehicle:add', 2, NULL, NULL, NULL, 1),
(1, '编辑车辆', 'vehicle:edit', 2, NULL, NULL, NULL, 2),
(1, '删除车辆', 'vehicle:delete', 2, NULL, NULL, NULL, 3),

-- 调度管理
(0, '调度管理', 'dispatch', 1, '/dispatch', 'Layout', 'calendar', 2),
(6, '我的申请', 'dispatch:my', 1, '/dispatch/my', 'dispatch/my', 'document', 1),
(6, '待我审批', 'dispatch:approve', 1, '/dispatch/approve', 'dispatch/approve', 'check', 2),
(6, '所有申请', 'dispatch:all', 1, '/dispatch/all', 'dispatch/all', 'list', 3),

-- 使用记录
(0, '使用记录', 'usage', 1, '/usage', 'Layout', 'document', 3),
(11, '使用记录列表', 'usage:list', 1, '/usage/list', 'usage/index', 'list', 1),

-- 油耗管理
(0, '油耗管理', 'fuel', 1, '/fuel', 'Layout', 'oil', 4),
(13, '油耗登记', 'fuel:register', 1, '/fuel/register', 'fuel/register', 'edit', 1),
(13, '油耗记录', 'fuel:list', 1, '/fuel/list', 'fuel/list', 'list', 2),

-- 维保管理
(0, '维保管理', 'maintenance', 1, '/maintenance', 'Layout', 'tools', 5),
(16, '维保记录', 'maintenance:list', 1, '/maintenance/list', 'maintenance/index', 'list', 1),
(16, '新增维保', 'maintenance:add', 2, NULL, NULL, NULL, 1),

-- 系统管理
(0, '系统管理', 'system', 1, '/system', 'Layout', 'setting', 6),
(19, '用户管理', 'system:user', 1, '/system/user', 'system/user', 'user', 1),
(19, '角色管理', 'system:role', 1, '/system/role', 'system/role', 'peoples', 2),
(19, '操作日志', 'system:log', 1, '/system/log', 'system/log', 'log', 3);

-- 初始化角色权限关联（管理员拥有所有权限）
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, id FROM sys_permission;

-- 初始化用户（密码都是123456）
INSERT INTO sys_user (username, password, real_name, phone, department, status) VALUES
('admin', '$2a$10$Eq.wrF2p3QKv4jKc9M7L6OaO29iFb2gH5d8c7b6a5s4d3f2q1r0p9', '管理员', '13800138001', '综合部', 1),
('approver', '$2a$10$Eq.wrF2p3QKv4jKc9M7L6OaO29iFb2gH5d8c7b6a5s4d3f2q1r0p9', '张审批', '13800138002', '综合部', 1),
('user1', '$2a$10$Eq.wrF2p3QKv4jKc9M7L6OaO29iFb2gH5d8c7b6a5s4d3f2q1r0p9', '李员工', '13800138003', '市场部', 1);

-- 初始化用户角色关联
INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1),
(2, 2),
(3, 3);

-- 初始化车辆数据
INSERT INTO bus_vehicle (plate_number, vehicle_type, vehicle_model, brand, color, buy_date, mileage, fuel_capacity, status) VALUES
('京A12345', '轿车', '帕萨特', '大众', '黑色', '2022-01-15', 50000, 60, 1),
('京A23456', 'SUV', 'CR-V', '本田', '白色', '2022-03-20', 35000, 58, 1),
('京A34567', '商务车', 'GL8', '别克', '黑色', '2021-06-10', 80000, 77, 1),
('京A45678', '轿车', '迈腾', '大众', '灰色', '2023-02-05', 15000, 70, 1);
