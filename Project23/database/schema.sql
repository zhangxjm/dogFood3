-- 创建数据库
CREATE DATABASE IF NOT EXISTS training_exam DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE training_exam;

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    avatar VARCHAR(500) COMMENT '头像',
    role VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色：ADMIN-管理员，USER-员工',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 课程分类表
CREATE TABLE IF NOT EXISTS course_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    category_name VARCHAR(100) NOT NULL COMMENT '分类名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父分类ID，0表示顶级分类',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程分类表';

-- 课程表
CREATE TABLE IF NOT EXISTS course (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '课程ID',
    course_name VARCHAR(200) NOT NULL COMMENT '课程名称',
    category_id BIGINT COMMENT '分类ID',
    description TEXT COMMENT '课程描述',
    cover_image VARCHAR(500) COMMENT '封面图片',
    video_url VARCHAR(500) COMMENT '视频地址',
    document_url VARCHAR(500) COMMENT '文档地址',
    duration INT DEFAULT 0 COMMENT '课程时长（分钟）',
    view_count INT DEFAULT 0 COMMENT '观看次数',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-下架，1-上架',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    create_user_id BIGINT COMMENT '创建人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_category_id (category_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程表';

-- 用户课程学习记录表
CREATE TABLE IF NOT EXISTS user_course (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    course_id BIGINT NOT NULL COMMENT '课程ID',
    progress INT DEFAULT 0 COMMENT '学习进度（百分比）',
    learn_duration INT DEFAULT 0 COMMENT '已学习时长（分钟）',
    is_completed TINYINT DEFAULT 0 COMMENT '是否完成：0-未完成，1-已完成',
    last_learn_time DATETIME COMMENT '最后学习时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_user_course (user_id, course_id),
    INDEX idx_user_id (user_id),
    INDEX idx_course_id (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户课程学习记录表';

-- 题库表
CREATE TABLE IF NOT EXISTS question_bank (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '题目ID',
    question_type VARCHAR(20) NOT NULL COMMENT '题目类型：SINGLE-单选，MULTIPLE-多选，JUDGE-判断',
    content TEXT NOT NULL COMMENT '题目内容',
    option_a TEXT COMMENT '选项A',
    option_b TEXT COMMENT '选项B',
    option_c TEXT COMMENT '选项C',
    option_d TEXT COMMENT '选项D',
    correct_answer VARCHAR(20) NOT NULL COMMENT '正确答案：单选/判断用A/B/C/D/对/错，多选用A,B,C组合',
    score DECIMAL(10, 2) DEFAULT 1.00 COMMENT '题目分值',
    difficulty VARCHAR(20) DEFAULT 'MEDIUM' COMMENT '难度：EASY-简单，MEDIUM-中等，HARD-困难',
    category_id BIGINT COMMENT '分类ID',
    analysis TEXT COMMENT '答案解析',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    create_user_id BIGINT COMMENT '创建人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_question_type (question_type),
    INDEX idx_category_id (category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题库表';

-- 试卷表
CREATE TABLE IF NOT EXISTS exam_paper (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '试卷ID',
    paper_name VARCHAR(200) NOT NULL COMMENT '试卷名称',
    description TEXT COMMENT '试卷描述',
    total_score DECIMAL(10, 2) DEFAULT 100.00 COMMENT '总分',
    pass_score DECIMAL(10, 2) DEFAULT 60.00 COMMENT '及格分',
    duration INT DEFAULT 60 COMMENT '考试时长（分钟）',
    question_count INT DEFAULT 0 COMMENT '题目总数',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-草稿，1-已发布，2-已归档',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    create_user_id BIGINT COMMENT '创建人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='试卷表';

-- 试卷题目关联表
CREATE TABLE IF NOT EXISTS exam_paper_question (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    paper_id BIGINT NOT NULL COMMENT '试卷ID',
    question_id BIGINT NOT NULL COMMENT '题目ID',
    sort_order INT DEFAULT 0 COMMENT '题目顺序',
    score DECIMAL(10, 2) DEFAULT 1.00 COMMENT '该题在试卷中的分值',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_paper_id (paper_id),
    INDEX idx_question_id (question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='试卷题目关联表';

-- 考试记录表
CREATE TABLE IF NOT EXISTS exam_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    paper_id BIGINT NOT NULL COMMENT '试卷ID',
    paper_name VARCHAR(200) COMMENT '试卷名称（冗余）',
    start_time DATETIME COMMENT '开始时间',
    submit_time DATETIME COMMENT '提交时间',
    duration INT DEFAULT 0 COMMENT '实际用时（分钟）',
    total_score DECIMAL(10, 2) DEFAULT 0.00 COMMENT '得分',
    pass_score DECIMAL(10, 2) DEFAULT 60.00 COMMENT '及格分',
    is_passed TINYINT DEFAULT 0 COMMENT '是否及格：0-不及格，1-及格',
    status VARCHAR(20) DEFAULT 'IN_PROGRESS' COMMENT '状态：IN_PROGRESS-进行中，SUBMITTED-已提交，GRADED-已批改',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_paper_id (paper_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试记录表';

-- 用户答题记录表
CREATE TABLE IF NOT EXISTS user_answer (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    exam_record_id BIGINT NOT NULL COMMENT '考试记录ID',
    question_id BIGINT NOT NULL COMMENT '题目ID',
    user_answer VARCHAR(200) COMMENT '用户答案',
    correct_answer VARCHAR(20) COMMENT '正确答案（冗余）',
    is_correct TINYINT DEFAULT 0 COMMENT '是否正确：0-错误，1-正确',
    score DECIMAL(10, 2) DEFAULT 0.00 COMMENT '得分',
    full_score DECIMAL(10, 2) DEFAULT 1.00 COMMENT '满分',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_exam_record_id (exam_record_id),
    INDEX idx_question_id (question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户答题记录表';

-- 注意：初始化数据由后端 DataInitializer 自动创建
-- 默认账号：
-- 管理员：admin / admin123
-- 员工：employee / 123456
