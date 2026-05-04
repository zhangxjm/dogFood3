-- 数据库初始化脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS office_supply DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE office_supply;

-- 角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    description VARCHAR(200) COMMENT '角色描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 部门表
CREATE TABLE IF NOT EXISTS sys_department (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '部门ID',
    dept_name VARCHAR(100) NOT NULL COMMENT '部门名称',
    dept_code VARCHAR(50) NOT NULL UNIQUE COMMENT '部门编码',
    parent_id BIGINT DEFAULT 0 COMMENT '父部门ID',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(200) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    dept_id BIGINT COMMENT '部门ID',
    status TINYINT DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (dept_id) REFERENCES sys_department(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS sys_user_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_role (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES sys_user(id),
    FOREIGN KEY (role_id) REFERENCES sys_role(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 办公用品分类表
CREATE TABLE IF NOT EXISTS supply_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    category_name VARCHAR(100) NOT NULL COMMENT '分类名称',
    category_code VARCHAR(50) NOT NULL UNIQUE COMMENT '分类编码',
    parent_id BIGINT DEFAULT 0 COMMENT '父分类ID',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='办公用品分类表';

-- 办公用品表
CREATE TABLE IF NOT EXISTS supply (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '办公用品ID',
    supply_name VARCHAR(100) NOT NULL COMMENT '办公用品名称',
    supply_code VARCHAR(50) NOT NULL UNIQUE COMMENT '办公用品编码',
    category_id BIGINT NOT NULL COMMENT '分类ID',
    specification VARCHAR(200) COMMENT '规格型号',
    unit VARCHAR(20) COMMENT '计量单位',
    min_stock INT DEFAULT 0 COMMENT '最低库存（预警值）',
    max_stock INT DEFAULT 1000 COMMENT '最高库存',
    status TINYINT DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (category_id) REFERENCES supply_category(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='办公用品表';

-- 库存表
CREATE TABLE IF NOT EXISTS inventory (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '库存ID',
    supply_id BIGINT NOT NULL COMMENT '办公用品ID',
    quantity INT DEFAULT 0 COMMENT '库存数量',
    unit_price DECIMAL(10,2) DEFAULT 0.00 COMMENT '单价',
    total_value DECIMAL(10,2) DEFAULT 0.00 COMMENT '库存总价值',
    warehouse VARCHAR(100) COMMENT '仓库位置',
    last_in_time DATETIME COMMENT '最后入库时间',
    last_out_time DATETIME COMMENT '最后出库时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (supply_id) REFERENCES supply(id),
    UNIQUE KEY uk_supply (supply_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存表';

-- 申领单表
CREATE TABLE IF NOT EXISTS requisition (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '申领单ID',
    requisition_no VARCHAR(50) NOT NULL UNIQUE COMMENT '申领单号',
    user_id BIGINT NOT NULL COMMENT '申请人ID',
    dept_id BIGINT COMMENT '申请部门ID',
    total_quantity INT DEFAULT 0 COMMENT '申领总数量',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待审批，1-已通过，2-已拒绝，3-已领用',
    apply_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    approve_time DATETIME COMMENT '审批时间',
    approve_by BIGINT COMMENT '审批人ID',
    approve_remark VARCHAR(500) COMMENT '审批备注',
    receive_time DATETIME COMMENT '领用时间',
    remark VARCHAR(500) COMMENT '申请备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES sys_user(id),
    FOREIGN KEY (dept_id) REFERENCES sys_department(id),
    FOREIGN KEY (approve_by) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='申领单表';

-- 申领明细表
CREATE TABLE IF NOT EXISTS requisition_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '明细ID',
    requisition_id BIGINT NOT NULL COMMENT '申领单ID',
    supply_id BIGINT NOT NULL COMMENT '办公用品ID',
    quantity INT DEFAULT 0 COMMENT '申领数量',
    approved_quantity INT DEFAULT 0 COMMENT '批准数量',
    receive_quantity INT DEFAULT 0 COMMENT '已领数量',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (requisition_id) REFERENCES requisition(id),
    FOREIGN KEY (supply_id) REFERENCES supply(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='申领明细表';

-- 采购记录表
CREATE TABLE IF NOT EXISTS purchase_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '采购记录ID',
    purchase_no VARCHAR(50) NOT NULL UNIQUE COMMENT '采购单号',
    supply_id BIGINT NOT NULL COMMENT '办公用品ID',
    quantity INT DEFAULT 0 COMMENT '采购数量',
    unit_price DECIMAL(10,2) DEFAULT 0.00 COMMENT '采购单价',
    total_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '采购总金额',
    supplier VARCHAR(200) COMMENT '供应商',
    purchase_date DATE COMMENT '采购日期',
    purchase_by BIGINT COMMENT '采购人ID',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (supply_id) REFERENCES supply(id),
    FOREIGN KEY (purchase_by) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购记录表';

-- 库存盘点表
CREATE TABLE IF NOT EXISTS inventory_check (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '盘点ID',
    check_no VARCHAR(50) NOT NULL UNIQUE COMMENT '盘点单号',
    supply_id BIGINT NOT NULL COMMENT '办公用品ID',
    book_quantity INT DEFAULT 0 COMMENT '账面数量',
    actual_quantity INT DEFAULT 0 COMMENT '实际数量',
    diff_quantity INT DEFAULT 0 COMMENT '差异数量',
    diff_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '差异金额',
    check_date DATE COMMENT '盘点日期',
    check_by BIGINT COMMENT '盘点人ID',
    remark VARCHAR(500) COMMENT '备注',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待确认，1-已确认',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (supply_id) REFERENCES supply(id),
    FOREIGN KEY (check_by) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存盘点表';

-- 初始化角色数据
INSERT INTO sys_role (role_name, role_code, description) VALUES 
('管理员', 'ADMIN', '系统管理员，拥有全部权限'),
('普通员工', 'USER', '普通员工，可申领办公用品');

-- 初始化部门数据
INSERT INTO sys_department (dept_name, dept_code, parent_id, sort_order) VALUES 
('总公司', 'HEAD_OFFICE', 0, 1),
('行政部', 'ADMIN_DEPT', 1, 2),
('财务部', 'FINANCE_DEPT', 1, 3),
('技术部', 'TECH_DEPT', 1, 4),
('市场部', 'MARKET_DEPT', 1, 5),
('人力资源部', 'HR_DEPT', 1, 6);

-- 初始化用户数据（密码：123456，BCrypt加密）
INSERT INTO sys_user (username, password, real_name, email, phone, dept_id, status) VALUES 
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '系统管理员', 'admin@office.com', '13800138000', 1, 1),
('user', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '普通员工', 'user@office.com', '13800138001', 2, 1);

-- 初始化用户角色关联
INSERT INTO sys_user_role (user_id, role_id) VALUES 
(1, 1),
(2, 2);

-- 初始化办公用品分类
INSERT INTO supply_category (category_name, category_code, parent_id, sort_order) VALUES 
('书写工具', 'WRITE_TOOLS', 0, 1),
('办公用纸', 'OFFICE_PAPER', 0, 2),
('办公设备', 'OFFICE_EQUIP', 0, 3),
('文件管理', 'FILE_MANAGE', 0, 4),
('桌面用品', 'DESK_SUPPLY', 0, 5);

-- 初始化办公用品
INSERT INTO supply (supply_name, supply_code, category_id, specification, unit, min_stock, max_stock, status) VALUES 
('中性笔（黑色）', 'PEN_001', 1, '0.5mm', '支', 50, 500, 1),
('中性笔（红色）', 'PEN_002', 1, '0.5mm', '支', 30, 300, 1),
('A4复印纸', 'PAPER_001', 2, '70g', '包', 20, 200, 1),
('打印纸（彩色）', 'PAPER_002', 2, 'A4 80g', '包', 10, 100, 1),
('计算器', 'EQUIP_001', 3, '桌面型', '台', 5, 50, 1),
('订书机', 'EQUIP_002', 3, '标准型', '个', 10, 100, 1),
('文件夹', 'FILE_001', 4, 'A4 蓝色', '个', 30, 300, 1),
('档案盒', 'FILE_002', 4, '牛皮纸', '个', 20, 200, 1),
('回形针', 'DESK_001', 5, '标准', '盒', 50, 500, 1),
('便利贴', 'DESK_002', 5, '76*76mm', '本', 30, 300, 1);

-- 初始化库存
INSERT INTO inventory (supply_id, quantity, unit_price, total_value, warehouse) VALUES 
(1, 100, 2.50, 250.00, '主仓库'),
(2, 80, 2.50, 200.00, '主仓库'),
(3, 50, 25.00, 1250.00, '主仓库'),
(4, 20, 35.00, 700.00, '主仓库'),
(5, 15, 85.00, 1275.00, '主仓库'),
(6, 25, 15.00, 375.00, '主仓库'),
(7, 60, 5.00, 300.00, '主仓库'),
(8, 40, 8.00, 320.00, '主仓库'),
(9, 80, 3.50, 280.00, '主仓库'),
(10, 50, 2.00, 100.00, '主仓库');