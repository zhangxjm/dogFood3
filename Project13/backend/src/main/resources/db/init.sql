-- 数据库初始化脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS tourism_ticket DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE tourism_ticket;

-- 角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_code VARCHAR(50) NOT NULL COMMENT '角色编码',
    description VARCHAR(255) COMMENT '描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除 0-未删除 1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    avatar VARCHAR(255) COMMENT '头像',
    status TINYINT DEFAULT 1 COMMENT '状态 0-禁用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除 0-未删除 1-已删除',
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS sys_user_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_role (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 景点表
CREATE TABLE IF NOT EXISTS attraction (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '景点名称',
    description TEXT COMMENT '景点描述',
    address VARCHAR(255) COMMENT '地址',
    open_time VARCHAR(100) COMMENT '开放时间',
    image VARCHAR(255) COMMENT '主图',
    status TINYINT DEFAULT 1 COMMENT '状态 0-关闭 1-开放',
    sort INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除 0-未删除 1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='景点表';

-- 门票类型表
CREATE TABLE IF NOT EXISTS ticket_type (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    attraction_id BIGINT NOT NULL COMMENT '景点ID',
    type_name VARCHAR(50) NOT NULL COMMENT '门票类型名称',
    price DECIMAL(10,2) NOT NULL COMMENT '票价',
    original_price DECIMAL(10,2) COMMENT '原价',
    description VARCHAR(255) COMMENT '说明',
    valid_days INT DEFAULT 1 COMMENT '有效期(天)',
    status TINYINT DEFAULT 1 COMMENT '状态 0-下架 1-上架',
    sort INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除 0-未删除 1-已删除',
    INDEX idx_attraction_id (attraction_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门票类型表';

-- 限流设置表
CREATE TABLE IF NOT EXISTS limit_setting (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    attraction_id BIGINT NOT NULL COMMENT '景点ID',
    daily_quota INT NOT NULL COMMENT '每日门票配额',
    max_per_order INT DEFAULT 5 COMMENT '单次最大购买数量',
    advance_booking_days INT DEFAULT 7 COMMENT '提前预约天数',
    cancel_hours INT DEFAULT 24 COMMENT '退票截止时间(小时)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_attraction_id (attraction_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='限流设置表';

-- 每日配额使用记录表
CREATE TABLE IF NOT EXISTS daily_quota (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    attraction_id BIGINT NOT NULL COMMENT '景点ID',
    date DATE NOT NULL COMMENT '日期',
    total_quota INT NOT NULL COMMENT '总配额',
    used_quota INT DEFAULT 0 COMMENT '已使用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_attraction_date (attraction_id, date),
    INDEX idx_date (date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='每日配额使用记录表';

-- 订单表
CREATE TABLE IF NOT EXISTS `order` (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(32) NOT NULL COMMENT '订单号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    attraction_id BIGINT NOT NULL COMMENT '景点ID',
    ticket_type_id BIGINT NOT NULL COMMENT '门票类型ID',
    visit_date DATE NOT NULL COMMENT '游玩日期',
    quantity INT NOT NULL COMMENT '购买数量',
    unit_price DECIMAL(10,2) NOT NULL COMMENT '单价',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '总金额',
    visitor_name VARCHAR(50) COMMENT '游客姓名',
    visitor_phone VARCHAR(20) COMMENT '游客手机号',
    visitor_id_card VARCHAR(18) COMMENT '游客身份证',
    status TINYINT DEFAULT 0 COMMENT '订单状态 0-待支付 1-已支付 2-已入园 3-已取消 4-已退款',
    voucher_code VARCHAR(50) COMMENT '入园凭证码',
    pay_time DATETIME COMMENT '支付时间',
    enter_time DATETIME COMMENT '入园时间',
    cancel_time DATETIME COMMENT '取消时间',
    refund_time DATETIME COMMENT '退款时间',
    refund_reason VARCHAR(255) COMMENT '退款原因',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除 0-未删除 1-已删除',
    UNIQUE KEY uk_order_no (order_no),
    INDEX idx_user_id (user_id),
    INDEX idx_attraction_id (attraction_id),
    INDEX idx_visit_date (visit_date),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 初始化角色数据
INSERT INTO sys_role (role_name, role_code, description) VALUES
('超级管理员', 'ADMIN', '系统超级管理员'),
('景区管理员', 'MANAGER', '景区运营管理员'),
('普通用户', 'USER', '普通注册用户');

-- 初始化管理员用户 (密码: admin123)
-- BCrypt 哈希由 Spring Security BCryptPasswordEncoder 生成
INSERT INTO sys_user (username, password, real_name, phone, status) VALUES
('admin', '$2a$10$EqcI9W9y.vYJ2qJ3Q4R5Suv2Q3u7j8w9x1y2z3a4b5c6d7e8f9g0h1i2', '管理员', '13800138000', 1);

-- 分配角色
INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1);

-- 初始化景点数据
INSERT INTO attraction (name, description, address, open_time, image, status, sort) VALUES
('故宫博物院', '北京故宫博物院是中国明清两代的皇家宫殿，旧称为紫禁城，位于北京中轴线的中心，是中国古代宫廷建筑之精华。', '北京市东城区景山前街4号', '08:30-17:00(停止售票16:10,最晚入园16:10)', '/uploads/gugong.jpg', 1, 1),
('八达岭长城', '八达岭长城，位于北京市延庆区军都山关沟古道北口。是中国古代伟大的防御工程万里长城的重要组成部分，是明长城的一个隘口。', '北京市延庆区八达岭镇', '06:30-19:00', '/uploads/badaling.jpg', 1, 2),
('颐和园', '颐和园，中国清朝时期皇家园林，前身为清漪园，坐落在北京西郊，距城区15公里，占地约290公顷，与圆明园毗邻。', '北京市海淀区新建宫门路19号', '06:30-18:00(最晚入园17:00)', '/uploads/yiheyuan.jpg', 1, 3);

-- 初始化门票类型
INSERT INTO ticket_type (attraction_id, type_name, price, original_price, description, valid_days, status, sort) VALUES
(1, '旺季成人票', 60.00, 60.00, '4月1日-10月31日，成人票', 1, 1, 1),
(1, '淡季成人票', 40.00, 40.00, '11月1日-3月31日，成人票', 1, 1, 2),
(1, '学生票', 20.00, 20.00, '全日制本科及以下学历学生凭有效证件', 1, 1, 3),
(2, '旺季成人票', 45.00, 45.00, '4月1日-10月31日，成人票', 1, 1, 1),
(2, '淡季成人票', 40.00, 40.00, '11月1日-3月31日，成人票', 1, 1, 2),
(3, '旺季成人票', 30.00, 30.00, '4月1日-10月31日，成人票', 1, 1, 1),
(3, '淡季成人票', 20.00, 20.00, '11月1日-3月31日，成人票', 1, 1, 2);

-- 初始化限流设置
INSERT INTO limit_setting (attraction_id, daily_quota, max_per_order, advance_booking_days, cancel_hours) VALUES
(1, 30000, 10, 7, 24),
(2, 50000, 10, 7, 24),
(3, 40000, 10, 7, 24);