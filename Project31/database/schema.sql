-- 书法艺术培训机构管理系统数据库
-- 数据库: calligraphy_training

-- 创建数据库
CREATE DATABASE IF NOT EXISTS calligraphy_training DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE calligraphy_training;

-- 角色表
CREATE TABLE IF NOT EXISTS `role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    `name` VARCHAR(50) NOT NULL COMMENT '角色名称',
    `code` VARCHAR(50) NOT NULL COMMENT '角色编码',
    `description` VARCHAR(200) COMMENT '角色描述',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 权限表
CREATE TABLE IF NOT EXISTS `permission` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '权限ID',
    `name` VARCHAR(50) NOT NULL COMMENT '权限名称',
    `code` VARCHAR(50) NOT NULL COMMENT '权限编码',
    `type` TINYINT NOT NULL COMMENT '权限类型: 1-菜单 2-按钮',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父权限ID',
    `path` VARCHAR(200) COMMENT '路径',
    `icon` VARCHAR(50) COMMENT '图标',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码',
    `real_name` VARCHAR(50) COMMENT '真实姓名',
    `gender` TINYINT COMMENT '性别: 1-男 2-女',
    `phone` VARCHAR(20) COMMENT '手机号',
    `email` VARCHAR(100) COMMENT '邮箱',
    `avatar` VARCHAR(255) COMMENT '头像',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 1-启用 0-禁用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS `user_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 角色权限关联表
CREATE TABLE IF NOT EXISTS `role_permission` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `permission_id` BIGINT NOT NULL COMMENT '权限ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_permission` (`role_id`, `permission_id`),
    KEY `idx_role_id` (`role_id`),
    KEY `idx_permission_id` (`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- 学员表
CREATE TABLE IF NOT EXISTS `student` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '学员ID',
    `user_id` BIGINT COMMENT '关联用户ID',
    `name` VARCHAR(50) NOT NULL COMMENT '学员姓名',
    `gender` TINYINT COMMENT '性别: 1-男 2-女',
    `phone` VARCHAR(20) COMMENT '联系电话',
    `parent_phone` VARCHAR(20) COMMENT '家长电话',
    `email` VARCHAR(100) COMMENT '邮箱',
    `address` VARCHAR(200) COMMENT '地址',
    `birthday` DATE COMMENT '出生日期',
    `join_date` DATE COMMENT '加入日期',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 1-在读 0-退学',
    `remark` TEXT COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学员表';

-- 教师表
CREATE TABLE IF NOT EXISTS `teacher` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '教师ID',
    `user_id` BIGINT COMMENT '关联用户ID',
    `name` VARCHAR(50) NOT NULL COMMENT '教师姓名',
    `gender` TINYINT COMMENT '性别: 1-男 2-女',
    `phone` VARCHAR(20) COMMENT '联系电话',
    `email` VARCHAR(100) COMMENT '邮箱',
    `specialty` VARCHAR(200) COMMENT '专长',
    `introduction` TEXT COMMENT '简介',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 1-在职 0-离职',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教师表';

-- 课程表
CREATE TABLE IF NOT EXISTS `course` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '课程ID',
    `name` VARCHAR(100) NOT NULL COMMENT '课程名称',
    `teacher_id` BIGINT NOT NULL COMMENT '授课教师ID',
    `course_type` TINYINT NOT NULL COMMENT '课程类型: 1-硬笔 2-软笔 3-综合',
    `level` TINYINT DEFAULT 1 COMMENT '课程级别: 1-初级 2-中级 3-高级',
    `description` TEXT COMMENT '课程描述',
    `total_hours` INT NOT NULL COMMENT '总课时',
    `price_per_hour` DECIMAL(10, 2) NOT NULL COMMENT '单价/课时',
    `total_price` DECIMAL(10, 2) NOT NULL COMMENT '总价',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 1-启用 0-禁用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除',
    PRIMARY KEY (`id`),
    KEY `idx_teacher_id` (`teacher_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程表';

-- 学员课程关联表
CREATE TABLE IF NOT EXISTS `student_course` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `student_id` BIGINT NOT NULL COMMENT '学员ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    `total_hours` INT NOT NULL COMMENT '购买课时',
    `remaining_hours` INT NOT NULL COMMENT '剩余课时',
    `used_hours` INT DEFAULT 0 COMMENT '已用课时',
    `total_amount` DECIMAL(10, 2) NOT NULL COMMENT '总金额',
    `paid_amount` DECIMAL(10, 2) DEFAULT 0 COMMENT '已付金额',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 1-进行中 2-已完成 0-已暂停',
    `start_date` DATE COMMENT '开始日期',
    `end_date` DATE COMMENT '结束日期',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除',
    PRIMARY KEY (`id`),
    KEY `idx_student_id` (`student_id`),
    KEY `idx_course_id` (`course_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学员课程关联表';

-- 课程表安排表
CREATE TABLE IF NOT EXISTS `course_schedule` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    `teacher_id` BIGINT NOT NULL COMMENT '教师ID',
    `week_day` TINYINT NOT NULL COMMENT '星期几: 1-7',
    `start_time` TIME NOT NULL COMMENT '开始时间',
    `end_time` TIME NOT NULL COMMENT '结束时间',
    `classroom` VARCHAR(50) COMMENT '教室',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 1-启用 0-禁用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除',
    PRIMARY KEY (`id`),
    KEY `idx_course_id` (`course_id`),
    KEY `idx_teacher_id` (`teacher_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程表安排表';

-- 上课记录表
CREATE TABLE IF NOT EXISTS `attendance` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `student_course_id` BIGINT NOT NULL COMMENT '学员课程关联ID',
    `student_id` BIGINT NOT NULL COMMENT '学员ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    `schedule_id` BIGINT COMMENT '课程安排ID',
    `teacher_id` BIGINT NOT NULL COMMENT '教师ID',
    `attendance_date` DATE NOT NULL COMMENT '上课日期',
    `start_time` TIME NOT NULL COMMENT '开始时间',
    `end_time` TIME COMMENT '结束时间',
    `hours` INT DEFAULT 1 COMMENT '扣课时数',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 1-已签到 2-迟到 3-早退 4-缺席',
    `remark` TEXT COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除',
    PRIMARY KEY (`id`),
    KEY `idx_student_id` (`student_id`),
    KEY `idx_course_id` (`course_id`),
    KEY `idx_teacher_id` (`teacher_id`),
    KEY `idx_attendance_date` (`attendance_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='上课记录表';

-- 作业表
CREATE TABLE IF NOT EXISTS `homework` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '作业ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    `teacher_id` BIGINT NOT NULL COMMENT '发布教师ID',
    `title` VARCHAR(200) NOT NULL COMMENT '作业标题',
    `content` TEXT COMMENT '作业内容',
    `deadline` DATETIME COMMENT '截止时间',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 1-进行中 2-已截止',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除',
    PRIMARY KEY (`id`),
    KEY `idx_course_id` (`course_id`),
    KEY `idx_teacher_id` (`teacher_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作业表';

-- 作业提交表
CREATE TABLE IF NOT EXISTS `homework_submission` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '提交ID',
    `homework_id` BIGINT NOT NULL COMMENT '作业ID',
    `student_id` BIGINT NOT NULL COMMENT '学员ID',
    `content` TEXT COMMENT '提交内容',
    `attachments` TEXT COMMENT '附件URLs(JSON数组)',
    `submit_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 1-已提交 2-已批改 3-补交',
    `grade` DECIMAL(5, 2) COMMENT '成绩',
    `comment` TEXT COMMENT '评语',
    `grade_time` DATETIME COMMENT '批改时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除',
    PRIMARY KEY (`id`),
    KEY `idx_homework_id` (`homework_id`),
    KEY `idx_student_id` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作业提交表';

-- 成绩表
CREATE TABLE IF NOT EXISTS `grade` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '成绩ID',
    `student_id` BIGINT NOT NULL COMMENT '学员ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    `exam_name` VARCHAR(100) NOT NULL COMMENT '考试名称',
    `exam_type` TINYINT NOT NULL COMMENT '考试类型: 1-平时测验 2-中期考试 3-结业考试',
    `score` DECIMAL(5, 2) NOT NULL COMMENT '分数',
    `total_score` DECIMAL(5, 2) DEFAULT 100 COMMENT '总分',
    `rank` INT COMMENT '排名',
    `comment` TEXT COMMENT '评语',
    `exam_date` DATE COMMENT '考试日期',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除',
    PRIMARY KEY (`id`),
    KEY `idx_student_id` (`student_id`),
    KEY `idx_course_id` (`course_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩表';

-- 课时扣减记录表
CREATE TABLE IF NOT EXISTS `hour_deduction` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `student_course_id` BIGINT NOT NULL COMMENT '学员课程关联ID',
    `student_id` BIGINT NOT NULL COMMENT '学员ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    `attendance_id` BIGINT COMMENT '上课记录ID',
    `hours` INT NOT NULL COMMENT '扣减课时数',
    `before_hours` INT NOT NULL COMMENT '扣减前剩余课时',
    `after_hours` INT NOT NULL COMMENT '扣减后剩余课时',
    `reason` VARCHAR(200) COMMENT '扣减原因',
    `operator_id` BIGINT COMMENT '操作人ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_student_id` (`student_id`),
    KEY `idx_course_id` (`course_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课时扣减记录表';

-- 初始化角色数据
INSERT INTO `role` (`name`, `code`, `description`) VALUES
('管理员', 'ADMIN', '系统管理员，拥有所有权限'),
('教师', 'TEACHER', '教师，可以管理自己的课程和学生'),
('学员', 'STUDENT', '学员，可以查看自己的课程和作业');

-- 初始化权限数据
INSERT INTO `permission` (`name`, `code`, `type`, `parent_id`, `path`, `icon`, `sort`) VALUES
('学员管理', 'student:manage', 1, 0, '/student', 'user', 1),
('课程管理', 'course:manage', 1, 0, '/course', 'book', 2),
('上课打卡', 'attendance:manage', 1, 0, '/attendance', 'check', 3),
('作业管理', 'homework:manage', 1, 0, '/homework', 'file', 4),
('成绩管理', 'grade:manage', 1, 0, '/grade', 'trophy', 5),
('系统管理', 'system:manage', 1, 0, '/system', 'setting', 6),
('学员列表', 'student:list', 2, 1, '', '', 1),
('学员添加', 'student:add', 2, 1, '', '', 2),
('学员编辑', 'student:edit', 2, 1, '', '', 3),
('学员删除', 'student:delete', 2, 1, '', '', 4),
('课程列表', 'course:list', 2, 2, '', '', 1),
('课程添加', 'course:add', 2, 2, '', '', 2),
('课程编辑', 'course:edit', 2, 2, '', '', 3),
('课程删除', 'course:delete', 2, 2, '', '', 4),
('打卡列表', 'attendance:list', 2, 3, '', '', 1),
('打卡添加', 'attendance:add', 2, 3, '', '', 2),
('作业列表', 'homework:list', 2, 4, '', '', 1),
('作业发布', 'homework:add', 2, 4, '', '', 2),
('作业批改', 'homework:grade', 2, 4, '', '', 3),
('成绩列表', 'grade:list', 2, 5, '', '', 1),
('成绩录入', 'grade:add', 2, 5, '', '', 2),
('用户管理', 'user:manage', 2, 6, '', '', 1),
('角色管理', 'role:manage', 2, 6, '', '', 2);

-- 初始化管理员用户 (密码: 123456, 使用BCrypt加密)
INSERT INTO `user` (`username`, `password`, `real_name`, `phone`, `status`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '系统管理员', '13800138000', 1);

-- 分配角色
INSERT INTO `user_role` (`user_id`, `role_id`) VALUES
(1, 1);

-- 分配权限给管理员角色
INSERT INTO `role_permission` (`role_id`, `permission_id`)
SELECT 1, id FROM `permission`;

-- 分配权限给教师角色
INSERT INTO `role_permission` (`role_id`, `permission_id`) VALUES
(2, 1), (2, 7), (2, 8), (2, 9),
(2, 2), (2, 11), (2, 12), (2, 13),
(2, 3), (2, 16), (2, 17),
(2, 4), (2, 18), (2, 19), (2, 20),
(2, 5), (2, 21), (2, 22);

-- 分配权限给学员角色
INSERT INTO `role_permission` (`role_id`, `permission_id`) VALUES
(3, 1), (3, 7),
(3, 2), (3, 11),
(3, 3), (3, 16),
(3, 4), (3, 18),
(3, 5), (3, 21);