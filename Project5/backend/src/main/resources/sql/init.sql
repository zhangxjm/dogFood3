-- 创建数据库
CREATE DATABASE IF NOT EXISTS community_service DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE community_service;

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    avatar VARCHAR(255) COMMENT '头像',
    status TINYINT DEFAULT 1 COMMENT '状态 0禁用 1启用',
    role VARCHAR(20) DEFAULT 'resident' COMMENT '角色 admin管理员 resident住户 volunteer志愿者',
    house_id BIGINT COMMENT '关联住户ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 楼栋表
CREATE TABLE IF NOT EXISTS community_building (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '楼栋ID',
    building_name VARCHAR(50) NOT NULL COMMENT '楼栋名称',
    building_no VARCHAR(20) COMMENT '楼栋编号',
    floors INT DEFAULT 6 COMMENT '楼层数',
    units INT DEFAULT 2 COMMENT '单元数',
    rooms_per_floor INT DEFAULT 2 COMMENT '每层户数',
    description VARCHAR(500) COMMENT '描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='楼栋表';

-- 住户表
CREATE TABLE IF NOT EXISTS resident_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '住户ID',
    building_id BIGINT NOT NULL COMMENT '楼栋ID',
    unit_no VARCHAR(10) COMMENT '单元号',
    room_no VARCHAR(10) NOT NULL COMMENT '房间号',
    resident_name VARCHAR(50) NOT NULL COMMENT '户主姓名',
    phone VARCHAR(20) NOT NULL COMMENT '联系电话',
    id_card VARCHAR(18) COMMENT '身份证号',
    gender TINYINT COMMENT '性别 0女 1男',
    birth_date DATE COMMENT '出生日期',
    household_type VARCHAR(20) COMMENT '户口类型 常住 租住',
    check_in_date DATE COMMENT '入住日期',
    family_members INT DEFAULT 1 COMMENT '家庭人数',
    emergency_contact VARCHAR(50) COMMENT '紧急联系人',
    emergency_phone VARCHAR(20) COMMENT '紧急联系电话',
    remarks VARCHAR(500) COMMENT '备注',
    status TINYINT DEFAULT 1 COMMENT '状态 0搬离 1居住中',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='住户信息表';

-- 社区公告表
CREATE TABLE IF NOT EXISTS community_notice (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '公告ID',
    title VARCHAR(200) NOT NULL COMMENT '公告标题',
    content TEXT NOT NULL COMMENT '公告内容',
    notice_type VARCHAR(20) DEFAULT 'notice' COMMENT '公告类型 notice普通公告 important重要通知 emergency紧急通知',
    cover_image VARCHAR(255) COMMENT '封面图片',
    publisher_id BIGINT NOT NULL COMMENT '发布人ID',
    publisher_name VARCHAR(50) COMMENT '发布人姓名',
    publish_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    start_time DATETIME COMMENT '开始生效时间',
    end_time DATETIME COMMENT '结束时间',
    is_top TINYINT DEFAULT 0 COMMENT '是否置顶 0否 1是',
    status TINYINT DEFAULT 0 COMMENT '状态 0待审核 1已发布 2已下架',
    view_count INT DEFAULT 0 COMMENT '浏览量',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社区公告表';

-- 便民资讯表
CREATE TABLE IF NOT EXISTS convenience_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '资讯ID',
    title VARCHAR(200) NOT NULL COMMENT '资讯标题',
    content TEXT NOT NULL COMMENT '资讯内容',
    info_type VARCHAR(20) COMMENT '资讯类型 life生活服务 policy政策法规 health健康养生 safety安全知识',
    cover_image VARCHAR(255) COMMENT '封面图片',
    publisher_id BIGINT NOT NULL COMMENT '发布人ID',
    publisher_name VARCHAR(50) COMMENT '发布人姓名',
    publish_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    source VARCHAR(100) COMMENT '资讯来源',
    is_top TINYINT DEFAULT 0 COMMENT '是否置顶 0否 1是',
    status TINYINT DEFAULT 0 COMMENT '状态 0待审核 1已发布 2已下架',
    view_count INT DEFAULT 0 COMMENT '浏览量',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='便民资讯表';

-- 社区活动表
CREATE TABLE IF NOT EXISTS community_activity (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '活动ID',
    activity_name VARCHAR(200) NOT NULL COMMENT '活动名称',
    activity_type VARCHAR(20) COMMENT '活动类型 culture文化娱乐 sports体育运动 volunteer志愿服务 festival节日活动',
    description TEXT COMMENT '活动描述',
    cover_image VARCHAR(255) COMMENT '封面图片',
    activity_location VARCHAR(200) COMMENT '活动地点',
    start_time DATETIME COMMENT '活动开始时间',
    end_time DATETIME COMMENT '活动结束时间',
    registration_deadline DATETIME COMMENT '报名截止时间',
    max_participants INT DEFAULT 0 COMMENT '最大参与人数 0无限制',
    current_participants INT DEFAULT 0 COMMENT '当前参与人数',
    organizer_id BIGINT NOT NULL COMMENT '组织者ID',
    organizer_name VARCHAR(50) COMMENT '组织者姓名',
    activity_status VARCHAR(20) DEFAULT 'draft' COMMENT '活动状态 draft草稿 published已发布 registration报名中 ongoing进行中 finished已结束',
    is_volunteer TINYINT DEFAULT 0 COMMENT '是否志愿者活动 0否 1是',
    volunteer_hours INT DEFAULT 0 COMMENT '志愿者服务时长(小时)',
    status TINYINT DEFAULT 0 COMMENT '审核状态 0待审核 1已通过 2已拒绝',
    view_count INT DEFAULT 0 COMMENT '浏览量',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社区活动表';

-- 活动报名表
CREATE TABLE IF NOT EXISTS activity_registration (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '报名ID',
    activity_id BIGINT NOT NULL COMMENT '活动ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    user_name VARCHAR(50) COMMENT '用户姓名',
    phone VARCHAR(20) COMMENT '联系电话',
    number_of_people INT DEFAULT 1 COMMENT '报名人数',
    registration_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
    status TINYINT DEFAULT 1 COMMENT '状态 0取消 1已报名 2已签到',
    check_in_time DATETIME COMMENT '签到时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY uk_activity_user (activity_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动报名表';

-- 邻里求助表
CREATE TABLE IF NOT EXISTS neighborhood_help (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '求助ID',
    user_id BIGINT NOT NULL COMMENT '发布人ID',
    user_name VARCHAR(50) COMMENT '发布人姓名',
    phone VARCHAR(20) COMMENT '联系电话',
    title VARCHAR(200) NOT NULL COMMENT '求助标题',
    content TEXT NOT NULL COMMENT '求助内容',
    help_type VARCHAR(20) COMMENT '求助类型 daily日常代劳 care陪护照顾 study学习辅导 other其他',
    images VARCHAR(1000) COMMENT '图片URLs,多个用逗号分隔',
    location VARCHAR(200) COMMENT '求助地点',
    reward VARCHAR(100) COMMENT '报酬说明',
    deadline DATETIME COMMENT '截止时间',
    contact_way VARCHAR(50) COMMENT '联系方式',
    status VARCHAR(20) DEFAULT 'published' COMMENT '状态 published已发布 helping帮助中 completed已完成 cancelled已取消',
    helper_id BIGINT COMMENT '帮助者ID',
    helper_name VARCHAR(50) COMMENT '帮助者姓名',
    helper_phone VARCHAR(20) COMMENT '帮助者电话',
    accept_time DATETIME COMMENT '接受时间',
    complete_time DATETIME COMMENT '完成时间',
    rating INT COMMENT '评价评分 1-5',
    comment VARCHAR(500) COMMENT '评价内容',
    view_count INT DEFAULT 0 COMMENT '浏览量',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='邻里求助表';

-- 便民报修表
CREATE TABLE IF NOT EXISTS repair_request (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '报修ID',
    user_id BIGINT NOT NULL COMMENT '报修人ID',
    user_name VARCHAR(50) COMMENT '报修人姓名',
    phone VARCHAR(20) NOT NULL COMMENT '联系电话',
    building_id BIGINT COMMENT '楼栋ID',
    room_no VARCHAR(20) COMMENT '房间号',
    repair_type VARCHAR(20) COMMENT '报修类型 water水电 plumbing管道 electrical电器 facility公共设施',
    title VARCHAR(200) NOT NULL COMMENT '报修标题',
    description TEXT NOT NULL COMMENT '问题描述',
    images VARCHAR(1000) COMMENT '图片URLs,多个用逗号分隔',
    urgency_level VARCHAR(20) DEFAULT 'normal' COMMENT '紧急程度 emergency紧急 normal一般 low不急',
    appointment_time DATETIME COMMENT '预约上门时间',
    status VARCHAR(20) DEFAULT 'pending' COMMENT '状态 pending待处理 assigned已派单 processing处理中 completed已完成 closed已关闭',
    handler_id BIGINT COMMENT '处理人ID',
    handler_name VARCHAR(50) COMMENT '处理人姓名',
    handler_phone VARCHAR(20) COMMENT '处理人电话',
    handle_time DATETIME COMMENT '处理时间',
    handle_description TEXT COMMENT '处理描述',
    handle_images VARCHAR(1000) COMMENT '处理后图片',
    cost DECIMAL(10,2) DEFAULT 0 COMMENT '维修费用',
    rating INT COMMENT '评价评分 1-5',
    comment VARCHAR(500) COMMENT '评价内容',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='便民报修表';

-- 投诉建议表
CREATE TABLE IF NOT EXISTS complaint_suggestion (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '提交人ID',
    user_name VARCHAR(50) COMMENT '提交人姓名',
    phone VARCHAR(20) COMMENT '联系电话',
    type VARCHAR(20) NOT NULL COMMENT '类型 complaint投诉 suggestion建议',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    content TEXT NOT NULL COMMENT '内容',
    images VARCHAR(1000) COMMENT '图片URLs,多个用逗号分隔',
    anonymous TINYINT DEFAULT 0 COMMENT '是否匿名 0否 1是',
    status VARCHAR(20) DEFAULT 'pending' COMMENT '状态 pending待处理 processing处理中 replied已回复 closed已关闭',
    handler_id BIGINT COMMENT '处理人ID',
    handler_name VARCHAR(50) COMMENT '处理人姓名',
    reply_content TEXT COMMENT '回复内容',
    reply_time DATETIME COMMENT '回复时间',
    is_satisfied TINYINT COMMENT '是否满意 0不满意 1满意',
    satisfaction_feedback VARCHAR(500) COMMENT '满意度反馈',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投诉建议表';

-- 志愿者信息表
CREATE TABLE IF NOT EXISTS volunteer_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '志愿者ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    volunteer_name VARCHAR(50) NOT NULL COMMENT '志愿者姓名',
    phone VARCHAR(20) NOT NULL COMMENT '联系电话',
    id_card VARCHAR(18) COMMENT '身份证号',
    gender TINYINT COMMENT '性别 0女 1男',
    birth_date DATE COMMENT '出生日期',
    photo VARCHAR(255) COMMENT '照片',
    address VARCHAR(200) COMMENT '居住地址',
    skills VARCHAR(500) COMMENT '技能特长',
    service_areas VARCHAR(500) COMMENT '服务领域',
    volunteer_code VARCHAR(50) UNIQUE COMMENT '志愿者编号',
    total_service_hours INT DEFAULT 0 COMMENT '累计服务时长(小时)',
    total_service_count INT DEFAULT 0 COMMENT '累计服务次数',
    rating INT DEFAULT 5 COMMENT '综合评分',
    status TINYINT DEFAULT 0 COMMENT '状态 0待审核 1已通过 2已拒绝 3已注销',
    apply_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    audit_time DATETIME COMMENT '审核时间',
    audit_user_id BIGINT COMMENT '审核人ID',
    audit_remark VARCHAR(500) COMMENT '审核备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='志愿者信息表';

-- 志愿者服务记录表
CREATE TABLE IF NOT EXISTS volunteer_service_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    volunteer_id BIGINT NOT NULL COMMENT '志愿者ID',
    activity_id BIGINT COMMENT '活动ID',
    activity_name VARCHAR(200) COMMENT '活动名称',
    service_content VARCHAR(500) COMMENT '服务内容',
    service_date DATE COMMENT '服务日期',
    service_hours INT DEFAULT 0 COMMENT '服务时长(小时)',
    service_location VARCHAR(200) COMMENT '服务地点',
    participants INT DEFAULT 0 COMMENT '服务人数',
    description TEXT COMMENT '详细描述',
    images VARCHAR(1000) COMMENT '图片URLs',
    rating INT COMMENT '评分 1-5',
    feedback VARCHAR(500) COMMENT '反馈评价',
    status TINYINT DEFAULT 0 COMMENT '状态 0待确认 1已确认',
    confirm_user_id BIGINT COMMENT '确认人ID',
    confirm_time DATETIME COMMENT '确认时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='志愿者服务记录表';

-- 初始化管理员账号 (密码: admin123)
INSERT INTO sys_user (username, password, real_name, phone, role, status) VALUES 
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '系统管理员', '13800138000', 'admin', 1);

-- 初始化楼栋数据
INSERT INTO community_building (building_name, building_no, floors, units, rooms_per_floor, description) VALUES 
('1号楼', 'A1', 11, 2, 4, '高层住宅楼'),
('2号楼', 'A2', 11, 2, 4, '高层住宅楼'),
('3号楼', 'B1', 6, 3, 2, '多层住宅楼'),
('4号楼', 'B2', 6, 3, 2, '多层住宅楼');

-- 初始化公告数据
INSERT INTO community_notice (title, content, notice_type, publisher_id, publisher_name, status, is_top) VALUES 
('关于春节期间社区活动安排的通知', '各位居民朋友：春节将至，社区将组织一系列文化活动，包括写春联、猜灯谜等，欢迎大家积极参与。具体时间安排请留意后续通知。', 'notice', 1, '管理员', 1, 1),
('小区电梯年度检修通知', '为保障电梯安全运行，物业公司将于本周末对小区所有电梯进行年度检修，届时部分电梯将暂停使用，请居民朋友们提前做好安排。', 'important', 1, '管理员', 1, 0),
('关于冬季防火安全的紧急通知', '冬季天干物燥，是火灾高发期。请各位居民注意用电用气安全，不要在楼道堆放杂物，严禁私拉乱接电线。如发现火情请及时拨打119。', 'emergency', 1, '管理员', 1, 1);
