-- ============================================================
-- 企业会议室预约审批系统数据库脚本
-- 数据库: meeting_room
-- ============================================================

CREATE DATABASE IF NOT EXISTS meeting_room CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE meeting_room;

-- ============================================================
-- 用户表
-- ============================================================
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    department VARCHAR(100) COMMENT '部门',
    status TINYINT DEFAULT 1 COMMENT '状态: 1-正常, 0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
    INDEX idx_username (username),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ============================================================
-- 角色表
-- ============================================================
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '角色ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    description VARCHAR(255) COMMENT '角色描述',
    status TINYINT DEFAULT 1 COMMENT '状态: 1-正常, 0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ============================================================
-- 用户角色关联表
-- ============================================================
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_role (user_id, role_id),
    INDEX idx_user_id (user_id),
    INDEX idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- ============================================================
-- 会议室表
-- ============================================================
DROP TABLE IF EXISTS meeting_room;
CREATE TABLE meeting_room (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '会议室ID',
    room_name VARCHAR(100) NOT NULL COMMENT '会议室名称',
    location VARCHAR(255) COMMENT '位置',
    capacity INT NOT NULL DEFAULT 10 COMMENT '容纳人数',
    equipment TEXT COMMENT '设备配置(用逗号分隔, 如:投影仪,白板,视频会议系统)',
    description VARCHAR(500) COMMENT '描述',
    status TINYINT DEFAULT 1 COMMENT '状态: 1-可用, 0-维护中, 2-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_status (status),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会议室表';

-- ============================================================
-- 预约表
-- ============================================================
DROP TABLE IF EXISTS meeting_reservation;
CREATE TABLE meeting_reservation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '预约ID',
    user_id BIGINT NOT NULL COMMENT '预约用户ID',
    room_id BIGINT NOT NULL COMMENT '会议室ID',
    meeting_topic VARCHAR(200) NOT NULL COMMENT '会议主题',
    meeting_description TEXT COMMENT '会议描述',
    attendee_count INT COMMENT '参会人数',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    approval_status TINYINT DEFAULT 1 COMMENT '审批状态: 0-待审批, 1-已通过, 2-已拒绝, 3-已取消',
    approver_id BIGINT COMMENT '审批人ID',
    approval_comment VARCHAR(500) COMMENT '审批意见',
    approval_time DATETIME COMMENT '审批时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_user_id (user_id),
    INDEX idx_room_id (room_id),
    INDEX idx_start_time (start_time),
    INDEX idx_end_time (end_time),
    INDEX idx_approval_status (approval_status),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

-- ============================================================
-- 初始化数据
-- ============================================================

-- 初始化角色
INSERT INTO sys_role (role_name, role_code, description) VALUES
('超级管理员', 'ADMIN', '系统管理员，拥有所有权限'),
('部门经理', 'MANAGER', '部门经理，可以审批预约'),
('普通员工', 'EMPLOYEE', '普通员工，可以预约会议室');

-- 初始化管理员用户(密码: admin123)
INSERT INTO sys_user (username, password, real_name, email, phone, department, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '系统管理员', 'admin@company.com', '13800138000', 'IT部', 1),
('manager', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '张经理', 'manager@company.com', '13800138001', '市场部', 1),
('employee', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '李员工', 'employee@company.com', '13800138002', '研发部', 1);

-- 用户角色关联
INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1),
(2, 2),
(3, 3);

-- 初始化会议室
INSERT INTO meeting_room (room_name, location, capacity, equipment, description, status) VALUES
('第一会议室', '3楼东侧', 10, '投影仪,白板,视频会议系统', '小型会议室，适合部门例会', 1),
('第二会议室', '3楼西侧', 20, '投影仪,白板,音响系统,视频会议系统', '中型会议室，适合跨部门会议', 1),
('大会议室', '5楼', 50, '投影仪,电子白板,音响系统,视频会议系统,麦克风', '大型会议室，适合全员大会', 1),
('培训室', '4楼', 30, '投影仪,白板,音响系统,培训桌椅', '培训专用会议室', 1),
('洽谈室A', '2楼', 6, '白板,茶水设备', '小型洽谈室，适合客户接待', 1),
('洽谈室B', '2楼', 4, '白板,视频会议系统', '小型洽谈室，适合远程沟通', 1);
