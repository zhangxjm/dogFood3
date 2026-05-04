CREATE DATABASE IF NOT EXISTS kindergarten DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE kindergarten;

CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    avatar VARCHAR(500) COMMENT '头像',
    role INT DEFAULT 2 COMMENT '角色：0管理员 1老师 2家长',
    class_id BIGINT COMMENT '班级ID',
    status INT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_role (role),
    INDEX idx_class_id (class_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE IF NOT EXISTS class_info (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    class_name VARCHAR(50) NOT NULL COMMENT '班级名称',
    class_code VARCHAR(20) COMMENT '班级编码',
    teacher_id BIGINT COMMENT '班主任ID',
    student_count INT DEFAULT 0 COMMENT '学生数量',
    max_count INT DEFAULT 30 COMMENT '最大人数',
    description VARCHAR(500) COMMENT '班级描述',
    status INT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_teacher_id (teacher_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班级表';

CREATE TABLE IF NOT EXISTS child (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL COMMENT '幼儿姓名',
    avatar VARCHAR(500) COMMENT '头像',
    gender INT DEFAULT 0 COMMENT '性别：0男 1女',
    birthday DATE COMMENT '出生日期',
    class_id BIGINT COMMENT '班级ID',
    parent_id BIGINT COMMENT '家长ID',
    health_status VARCHAR(200) COMMENT '健康状况',
    allergies VARCHAR(500) COMMENT '过敏史',
    emergency_contact VARCHAR(50) COMMENT '紧急联系人',
    emergency_phone VARCHAR(20) COMMENT '紧急联系电话',
    address VARCHAR(200) COMMENT '家庭住址',
    remark VARCHAR(500) COMMENT '备注',
    status INT DEFAULT 1 COMMENT '状态：0退学 1在读',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_class_id (class_id),
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='幼儿表';

CREATE TABLE IF NOT EXISTS notice (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL COMMENT '标题',
    content TEXT COMMENT '内容',
    cover VARCHAR(500) COMMENT '封面图',
    type INT DEFAULT 0 COMMENT '类型：0全园通知 1班级通知',
    class_id BIGINT COMMENT '班级ID（班级通知时有效',
    author_id BIGINT COMMENT '发布人ID',
    author_name VARCHAR(50) COMMENT '发布人姓名',
    read_count INT DEFAULT 0 COMMENT '阅读数',
    status INT DEFAULT 1 COMMENT '状态：0草稿 1已发布',
    top INT DEFAULT 0 COMMENT '是否置顶：0否 1是',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    publish_time DATETIME COMMENT '发布时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_class_id (class_id),
    INDEX idx_author_id (author_id),
    INDEX idx_type (type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知表';

CREATE TABLE IF NOT EXISTS recipe (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    recipe_date DATE NOT NULL COMMENT '食谱日期',
    breakfast VARCHAR(200) COMMENT '早餐',
    breakfast_img VARCHAR(500) COMMENT '早餐图片',
    lunch VARCHAR(200) COMMENT '午餐',
    lunch_img VARCHAR(500) COMMENT '午餐图片',
    dinner VARCHAR(200) COMMENT '晚餐',
    dinner_img VARCHAR(500) COMMENT '晚餐图片',
    snack VARCHAR(200) COMMENT '点心',
    snack_img VARCHAR(500) COMMENT '点心图片',
    nutrition VARCHAR(500) COMMENT '营养说明',
    creator_id BIGINT COMMENT '创建人ID',
    status INT DEFAULT 1 COMMENT '状态',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_recipe_date (recipe_date),
    INDEX idx_creator_id (creator_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='食谱表';

CREATE TABLE IF NOT EXISTS growth (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    child_id BIGINT NOT NULL COMMENT '幼儿ID',
    child_name VARCHAR(50) COMMENT '幼儿姓名',
    title VARCHAR(100) COMMENT '标题',
    content TEXT COMMENT '内容',
    images TEXT COMMENT '图片（JSON数组）',
    type INT DEFAULT 0 COMMENT '类型：0日常 1活动 2成绩',
    teacher_id BIGINT COMMENT '老师ID',
    teacher_name VARCHAR(50) COMMENT '老师姓名',
    like_count INT DEFAULT 0 COMMENT '点赞数',
    comment_count INT DEFAULT 0 COMMENT '评论数',
    status INT DEFAULT 1 COMMENT '状态',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_child_id (child_id),
    INDEX idx_teacher_id (teacher_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成长动态表';

CREATE TABLE IF NOT EXISTS leave_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    child_id BIGINT NOT NULL COMMENT '幼儿ID',
    child_name VARCHAR(50) COMMENT '幼儿姓名',
    parent_id BIGINT COMMENT '家长ID',
    parent_name VARCHAR(50) COMMENT '家长姓名',
    class_id BIGINT COMMENT '班级ID',
    start_date DATE NOT NULL COMMENT '开始日期',
    end_date DATE NOT NULL COMMENT '结束日期',
    days INT COMMENT '请假天数',
    reason VARCHAR(500) NOT NULL COMMENT '请假原因',
    images TEXT COMMENT '图片（JSON数组）',
    status INT DEFAULT 0 COMMENT '状态：0待审批 1已通过 2已拒绝',
    approver_id BIGINT COMMENT '审批人ID',
    approver_name VARCHAR(50) COMMENT '审批人姓名',
    approve_remark VARCHAR(500) COMMENT '审批备注',
    approve_time DATETIME COMMENT '审批时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_child_id (child_id),
    INDEX idx_parent_id (parent_id),
    INDEX idx_class_id (class_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='请假表';

CREATE TABLE IF NOT EXISTS homework (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL COMMENT '作业标题',
    content TEXT COMMENT '作业内容',
    attachments TEXT COMMENT '附件（JSON数组）',
    class_id BIGINT COMMENT '班级ID',
    teacher_id BIGINT COMMENT '老师ID',
    teacher_name VARCHAR(50) COMMENT '老师姓名',
    deadline DATETIME COMMENT '截止时间',
    total_count INT DEFAULT 0 COMMENT '总人数',
    submitted_count INT DEFAULT 0 COMMENT '已提交人数',
    status INT DEFAULT 1 COMMENT '状态：0草稿 1已发布',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_class_id (class_id),
    INDEX idx_teacher_id (teacher_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作业表';

CREATE TABLE IF NOT EXISTS activity (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL COMMENT '活动标题',
    content TEXT COMMENT '活动内容',
    cover VARCHAR(500) COMMENT '封面图',
    images TEXT COMMENT '图片（JSON数组）',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    location VARCHAR(200) COMMENT '活动地点',
    max_participants INT DEFAULT 0 COMMENT '最大参与人数',
    registered_count INT DEFAULT 0 COMMENT '已报名人数',
    class_id BIGINT COMMENT '班级ID',
    creator_id BIGINT COMMENT '创建人ID',
    creator_name VARCHAR(50) COMMENT '创建人姓名',
    status INT DEFAULT 1 COMMENT '状态：0未开始 1进行中 2已结束',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_class_id (class_id),
    INDEX idx_creator_id (creator_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动表';

CREATE TABLE IF NOT EXISTS activity_registration (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    activity_id BIGINT NOT NULL COMMENT '活动ID',
    child_id BIGINT NOT NULL COMMENT '幼儿ID',
    child_name VARCHAR(50) COMMENT '幼儿姓名',
    parent_id BIGINT COMMENT '家长ID',
    parent_name VARCHAR(50) COMMENT '家长姓名',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    participant_count INT DEFAULT 1 COMMENT '参与人数',
    remark VARCHAR(200) COMMENT '备注',
    status INT DEFAULT 1 COMMENT '状态',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_activity_child (activity_id, child_id),
    INDEX idx_activity_id (activity_id),
    INDEX idx_child_id (child_id),
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动报名表';

CREATE TABLE IF NOT EXISTS homework_submit (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    homework_id BIGINT NOT NULL COMMENT '作业ID',
    child_id BIGINT NOT NULL COMMENT '幼儿ID',
    child_name VARCHAR(50) COMMENT '幼儿姓名',
    parent_id BIGINT COMMENT '家长ID',
    content TEXT COMMENT '提交内容',
    attachments TEXT COMMENT '附件（JSON数组）',
    score INT COMMENT '评分',
    comment VARCHAR(500) COMMENT '老师评语',
    status INT DEFAULT 0 COMMENT '状态：0待批改 1已批改',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_homework_child (homework_id, child_id),
    INDEX idx_homework_id (homework_id),
    INDEX idx_child_id (child_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作业提交表';

INSERT INTO sys_user (username, password, real_name, phone, role, status) VALUES 
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIu', '管理员', '13800138000', 0, 1),
('teacher1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIu', '张老师', '13800138001', 1, 1),
('teacher2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIu', '李老师', '13800138002', 1, 1),
('parent1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIu', '王爸爸', '13800138003', 2, 1),
('parent2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIu', '刘妈妈', '13800138004', 2, 1);

INSERT INTO class_info (class_name, class_code, teacher_id, student_count, max_count, description, status) VALUES 
('小一班', 'XIAOYI', 2, 2, 30, '小班一班，欢迎小朋友们！', 1),
('小二班', 'XIAOER', 3, 0, 30, '小班二班', 1);

INSERT INTO child (name, gender, birthday, class_id, parent_id, health_status, allergies, emergency_contact, emergency_phone, address, status) VALUES 
('小明', 0, '2021-03-15', 1, 4, '健康', '无', '王爸爸', '13800138003', '北京市朝阳区', 1),
('小红', 1, '2021-05-20', 1, 5, '健康', '花粉过敏', '刘妈妈', '13800138004', '北京市海淀区', 1);

INSERT INTO notice (title, content, type, class_id, author_id, author_name, read_count, status, top, publish_time) VALUES 
('新学期开学通知', '亲爱的家长朋友们：新学期即将开始，请于9月1日正式开学，请提前做好准备。', 0, NULL, 1, '管理员', 100, 1, 1, NOW()),
('小一班家长会通知', '为了更好地了解孩子们在园情况，定于本周五下午3点召开家长会，请准时参加。', 1, 1, 2, '张老师', 2, 1, 0, NOW());

INSERT INTO recipe (recipe_date, breakfast, lunch, dinner, snack, nutrition, creator_id) VALUES 
(CURDATE(), '牛奶、鸡蛋、面包', '红烧肉、清炒西兰花、米饭、番茄蛋汤', '虾仁粥、小包子', '苹果、香蕉', '今日食谱营养均衡，包含蛋白质、维生素和碳水化合物', 1);

INSERT INTO activity (title, content, start_time, end_time, location, max_participants, registered_count, class_id, creator_id, creator_name, status) VALUES 
('亲子运动会', '为了增进亲子关系，特举办亲子运动会，请家长们积极参与。', DATE_ADD(NOW(), INTERVAL 3 DAY), DATE_ADD(NOW(), INTERVAL 3 DAY + INTERVAL 4 HOUR), '幼儿园操场', 30, 0, 1, 2, '张老师', 1);

INSERT INTO homework (title, content, class_id, teacher_id, teacher_name, deadline, total_count, submitted_count, status) VALUES 
('周末亲子作业', '请家长和孩子一起完成一幅画，主题是"我的家"，下周一上交。', 1, 2, '张老师', DATE_ADD(NOW(), INTERVAL 3 DAY), 2, 0, 1);
