-- 创建数据库
CREATE DATABASE IF NOT EXISTS coffee_shop DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE coffee_shop;

-- 分类表
CREATE TABLE IF NOT EXISTS category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    sort INT DEFAULT 0 COMMENT '排序',
    status INT DEFAULT 1 COMMENT '状态：1启用 0禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- 商品表
CREATE TABLE IF NOT EXISTS product (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '商品名称',
    category_id BIGINT NOT NULL COMMENT '分类ID',
    price DECIMAL(10, 2) NOT NULL COMMENT '商品价格',
    image VARCHAR(255) DEFAULT NULL COMMENT '商品图片',
    description VARCHAR(500) DEFAULT NULL COMMENT '商品描述',
    status INT DEFAULT 1 COMMENT '状态：1上架 0下架',
    sort INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    INDEX idx_category_id (category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 订单表
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(50) NOT NULL COMMENT '订单编号',
    member_id BIGINT DEFAULT NULL COMMENT '会员ID',
    total_amount DECIMAL(10, 2) NOT NULL COMMENT '商品总金额',
    discount_amount DECIMAL(10, 2) DEFAULT 0 COMMENT '优惠金额',
    pay_amount DECIMAL(10, 2) NOT NULL COMMENT '实付金额',
    payment_method VARCHAR(20) DEFAULT NULL COMMENT '支付方式：cash现金 wechat微信 alipay支付宝 member余额',
    status INT DEFAULT 0 COMMENT '订单状态：0待支付 1已支付',
    remark VARCHAR(255) DEFAULT NULL COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    pay_time DATETIME DEFAULT NULL COMMENT '支付时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    UNIQUE KEY uk_order_no (order_no),
    INDEX idx_member_id (member_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 订单明细表
CREATE TABLE IF NOT EXISTS order_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL COMMENT '订单ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    product_name VARCHAR(100) NOT NULL COMMENT '商品名称',
    product_image VARCHAR(255) DEFAULT NULL COMMENT '商品图片',
    price DECIMAL(10, 2) NOT NULL COMMENT '商品单价',
    quantity INT NOT NULL COMMENT '数量',
    amount DECIMAL(10, 2) NOT NULL COMMENT '小计金额',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    INDEX idx_order_id (order_id),
    INDEX idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

-- 会员表
CREATE TABLE IF NOT EXISTS member (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_no VARCHAR(50) NOT NULL COMMENT '会员编号',
    name VARCHAR(50) NOT NULL COMMENT '会员姓名',
    phone VARCHAR(20) NOT NULL COMMENT '手机号码',
    gender INT DEFAULT 0 COMMENT '性别：0未知 1男 2女',
    birthday DATE DEFAULT NULL COMMENT '生日',
    balance DECIMAL(10, 2) DEFAULT 0 COMMENT '账户余额',
    points DECIMAL(10, 2) DEFAULT 0 COMMENT '积分',
    level INT DEFAULT 1 COMMENT '会员等级：1普通会员 2VIP会员',
    remark VARCHAR(255) DEFAULT NULL COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    UNIQUE KEY uk_member_no (member_no),
    UNIQUE KEY uk_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员表';

-- 插入初始分类数据
INSERT INTO category (name, sort, status) VALUES
('咖啡类', 1, 1),
('茶饮类', 2, 1),
('甜点类', 3, 1),
('轻食类', 4, 1);

-- 插入初始商品数据
INSERT INTO product (name, category_id, price, description, status, sort) VALUES
('美式咖啡', 1, 18.00, '经典美式，醇香浓郁', 1, 1),
('拿铁咖啡', 1, 22.00, '丝滑奶香，醇厚咖啡', 1, 2),
('卡布奇诺', 1, 24.00, '绵密奶泡，香浓口感', 1, 3),
('摩卡咖啡', 1, 26.00, '巧克力与咖啡的完美融合', 1, 4),
('冰美式', 1, 20.00, '冰爽口感，提神醒脑', 1, 5),
('柠檬茶', 2, 16.00, '新鲜柠檬，清爽解腻', 1, 1),
('珍珠奶茶', 2, 18.00, 'Q弹珍珠，香浓奶茶', 1, 2),
('芒果茶', 2, 20.00, '新鲜芒果，香甜可口', 1, 3),
('芝士蛋糕', 3, 28.00, '浓郁芝士，入口即化', 1, 1),
('提拉米苏', 3, 32.00, '意式经典，层次丰富', 1, 2),
('抹茶慕斯', 3, 30.00, '清新抹茶，细腻绵密', 1, 3),
('三明治', 4, 22.00, '营养均衡，美味可口', 1, 1),
('蔬菜沙拉', 4, 18.00, '新鲜蔬菜，健康低脂', 1, 2);

-- 插入初始会员数据
INSERT INTO member (member_no, name, phone, gender, balance, points, level, remark) VALUES
('VIP202401010001', '张三', '13800138001', 1, 500.00, 1500.00, 2, 'VIP会员，消费满1000元'),
('VIP202401010002', '李四', '13800138002', 2, 200.00, 300.00, 1, '普通会员'),
('VIP202401010003', '王五', '13800138003', 1, 1000.00, 5000.00, 2, 'VIP会员，高消费客户');