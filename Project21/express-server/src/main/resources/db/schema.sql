CREATE DATABASE IF NOT EXISTS express_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE express_management;

CREATE TABLE IF NOT EXISTS employee (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    phone VARCHAR(20) COMMENT '手机号',
    role INT DEFAULT 2 COMMENT '角色：1-管理员，2-员工',
    status INT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0,
    INDEX idx_username (username),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工表';

CREATE TABLE IF NOT EXISTS express_package (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tracking_number VARCHAR(100) COMMENT '快递单号',
    pickup_code VARCHAR(20) UNIQUE COMMENT '取件码',
    sender_name VARCHAR(50) COMMENT '寄件人姓名',
    sender_phone VARCHAR(20) COMMENT '寄件人电话',
    sender_address VARCHAR(255) COMMENT '寄件人地址',
    receiver_name VARCHAR(50) COMMENT '收件人姓名',
    receiver_phone VARCHAR(20) COMMENT '收件人电话',
    receiver_address VARCHAR(255) COMMENT '收件人地址',
    express_company VARCHAR(50) COMMENT '快递公司',
    package_type VARCHAR(20) COMMENT '包裹类型',
    weight DOUBLE COMMENT '重量(kg)',
    freight DOUBLE COMMENT '运费',
    status INT DEFAULT 0 COMMENT '状态：0-待入库，1-在库，2-已取件，3-已过期，4-已退回',
    in_time DATETIME COMMENT '入库时间',
    out_time DATETIME COMMENT '出库时间',
    expire_time DATETIME COMMENT '过期时间',
    remark TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0,
    INDEX idx_pickup_code (pickup_code),
    INDEX idx_tracking_number (tracking_number),
    INDEX idx_status (status),
    INDEX idx_receiver_phone (receiver_phone),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='快递包裹表';

CREATE TABLE IF NOT EXISTS pickup_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    package_id BIGINT COMMENT '包裹ID',
    tracking_number VARCHAR(100) COMMENT '快递单号',
    pickup_code VARCHAR(20) COMMENT '取件码',
    receiver_name VARCHAR(50) COMMENT '收件人姓名',
    receiver_phone VARCHAR(20) COMMENT '收件人电话',
    pickup_person_name VARCHAR(50) COMMENT '取件人姓名',
    pickup_person_phone VARCHAR(20) COMMENT '取件人电话',
    id_card_number VARCHAR(50) COMMENT '身份证号',
    pickup_time DATETIME COMMENT '取件时间',
    remark TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0,
    INDEX idx_package_id (package_id),
    INDEX idx_pickup_code (pickup_code),
    INDEX idx_pickup_time (pickup_time),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='取件记录表';
