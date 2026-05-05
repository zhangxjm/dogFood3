CREATE TABLE IF NOT EXISTS user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) COMMENT '昵称',
    phone VARCHAR(20) COMMENT '手机号',
    role VARCHAR(20) DEFAULT 'STAFF' COMMENT '角色：ADMIN-管理员, STAFF-员工',
    status INT DEFAULT 1 COMMENT '状态：0-禁用, 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除：0-未删除, 1-已删除',
    INDEX idx_username (username),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE IF NOT EXISTS billiard_table (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '球桌ID',
    table_no VARCHAR(20) NOT NULL UNIQUE COMMENT '球桌编号',
    type VARCHAR(50) COMMENT '球桌类型：斯诺克、中式八球、九球等',
    hourly_rate DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '每小时单价',
    status INT DEFAULT 0 COMMENT '状态：0-空闲, 1-使用中, 2-维护中',
    description VARCHAR(255) COMMENT '描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除：0-未删除, 1-已删除',
    INDEX idx_table_no (table_no),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='球桌表';

CREATE TABLE IF NOT EXISTS member (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '会员ID',
    member_no VARCHAR(30) NOT NULL UNIQUE COMMENT '会员编号',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    phone VARCHAR(20) NOT NULL UNIQUE COMMENT '手机号',
    gender VARCHAR(10) COMMENT '性别',
    balance DECIMAL(12,2) DEFAULT 0 COMMENT '余额',
    total_recharge DECIMAL(12,2) DEFAULT 0 COMMENT '累计充值',
    total_consume_count INT DEFAULT 0 COMMENT '累计消费次数',
    total_consume_amount DECIMAL(12,2) DEFAULT 0 COMMENT '累计消费金额',
    status INT DEFAULT 1 COMMENT '状态：0-禁用, 1-启用',
    remark VARCHAR(255) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除：0-未删除, 1-已删除',
    INDEX idx_member_no (member_no),
    INDEX idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员表';

CREATE TABLE IF NOT EXISTS table_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    order_no VARCHAR(30) NOT NULL UNIQUE COMMENT '订单编号',
    table_id BIGINT NOT NULL COMMENT '球桌ID',
    member_id BIGINT COMMENT '会员ID',
    start_time DATETIME NOT NULL COMMENT '开台时间',
    end_time DATETIME COMMENT '结束时间',
    duration BIGINT COMMENT '时长（分钟）',
    hourly_rate DECIMAL(10,2) NOT NULL COMMENT '单价（元/小时）',
    total_amount DECIMAL(12,2) DEFAULT 0 COMMENT '总金额',
    discount_amount DECIMAL(12,2) DEFAULT 0 COMMENT '优惠金额',
    actual_amount DECIMAL(12,2) DEFAULT 0 COMMENT '实际金额',
    payment_method VARCHAR(20) COMMENT '支付方式：CASH-现金, WECHAT-微信, ALIPAY-支付宝, MEMBER-会员余额',
    status INT DEFAULT 0 COMMENT '状态：0-进行中, 1-已结算, 2-已取消',
    operator_id BIGINT COMMENT '操作人ID',
    remark VARCHAR(255) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_order_no (order_no),
    INDEX idx_table_id (table_id),
    INDEX idx_member_id (member_id),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='球桌订单表';

CREATE TABLE IF NOT EXISTS member_recharge (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '充值记录ID',
    recharge_no VARCHAR(30) NOT NULL UNIQUE COMMENT '充值单号',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    recharge_amount DECIMAL(12,2) NOT NULL COMMENT '充值金额',
    gift_amount DECIMAL(12,2) DEFAULT 0 COMMENT '赠送金额',
    total_amount DECIMAL(12,2) NOT NULL COMMENT '到账金额',
    payment_method VARCHAR(20) COMMENT '支付方式：CASH-现金, WECHAT-微信, ALIPAY-支付宝',
    operator_id BIGINT COMMENT '操作人ID',
    remark VARCHAR(255) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_recharge_no (recharge_no),
    INDEX idx_member_id (member_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员充值记录表';

CREATE TABLE IF NOT EXISTS consume_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '消费记录ID',
    record_no VARCHAR(30) NOT NULL UNIQUE COMMENT '记录编号',
    order_id BIGINT COMMENT '订单ID',
    member_id BIGINT COMMENT '会员ID',
    table_id BIGINT COMMENT '球桌ID',
    consume_type VARCHAR(20) COMMENT '消费类型：TABLE-球桌消费',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    duration BIGINT COMMENT '时长（分钟）',
    unit_price DECIMAL(10,2) COMMENT '单价',
    amount DECIMAL(12,2) COMMENT '消费金额',
    discount DECIMAL(12,2) DEFAULT 0 COMMENT '优惠金额',
    actual_amount DECIMAL(12,2) COMMENT '实际金额',
    payment_method VARCHAR(20) COMMENT '支付方式',
    operator_id BIGINT COMMENT '操作人ID',
    remark VARCHAR(255) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_record_no (record_no),
    INDEX idx_order_id (order_id),
    INDEX idx_member_id (member_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消费记录表';
