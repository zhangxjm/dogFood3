-- ============================================
-- 问卷调研系统数据库初始化脚本
-- 数据库: survey_system
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS survey_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE survey_system;

-- --------------------------------------------
-- 用户表
-- --------------------------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码(MD5加密)',
    `role` VARCHAR(20) NOT NULL DEFAULT 'user' COMMENT '角色: admin-管理员, user-普通用户',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标识: 0-未删除, 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- --------------------------------------------
-- 问卷表
-- --------------------------------------------
DROP TABLE IF EXISTS `survey`;
CREATE TABLE `survey` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '问卷ID',
    `title` VARCHAR(200) NOT NULL COMMENT '问卷标题',
    `description` TEXT COMMENT '问卷描述',
    `creator_id` BIGINT NOT NULL COMMENT '创建者ID',
    `creator_name` VARCHAR(50) NOT NULL COMMENT '创建者名称',
    `status` VARCHAR(20) NOT NULL DEFAULT 'draft' COMMENT '状态: draft-草稿, published-已发布, closed-已关闭',
    `questions` TEXT COMMENT '问卷问题JSON',
    `visit_count` INT NOT NULL DEFAULT 0 COMMENT '访问次数',
    `answer_count` INT NOT NULL DEFAULT 0 COMMENT '回答次数',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标识: 0-未删除, 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_creator_id` (`creator_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='问卷表';

-- --------------------------------------------
-- 问卷回答表
-- --------------------------------------------
DROP TABLE IF EXISTS `survey_response`;
CREATE TABLE `survey_response` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '回答ID',
    `survey_id` BIGINT NOT NULL COMMENT '问卷ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '回答者用户ID(未登录为NULL)',
    `respondent_name` VARCHAR(50) DEFAULT NULL COMMENT '回答者名称',
    `answers` TEXT NOT NULL COMMENT '回答内容JSON',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '回答时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标识: 0-未删除, 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_survey_id` (`survey_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='问卷回答表';

-- --------------------------------------------
-- 初始化数据
-- --------------------------------------------

-- 管理员账号: admin / 123456 (MD5: e10adc3949ba59abbe56e057f20f883e)
INSERT INTO `user` (`username`, `password`, `role`) VALUES 
('admin', 'e10adc3949ba59abbe56e057f20f883e', 'admin');

-- 测试用户: user1 / 123456
INSERT INTO `user` (`username`, `password`, `role`) VALUES 
('user1', 'e10adc3949ba59abbe56e057f20f883e', 'user');

-- 示例问卷数据
INSERT INTO `survey` (`title`, `description`, `creator_id`, `creator_name`, `status`, `questions`, `visit_count`, `answer_count`) VALUES 
('用户满意度调查问卷', '感谢您参与本次调查，您的反馈对我们非常重要！', 1, 'admin', 'published', 
'[
    {
        "order": 1,
        "type": "single",
        "title": "您对我们的产品整体满意度如何？",
        "required": true,
        "options": [
            {"label": "A", "content": "非常满意"},
            {"label": "B", "content": "满意"},
            {"label": "C", "content": "一般"},
            {"label": "D", "content": "不满意"}
        ]
    },
    {
        "order": 2,
        "type": "multiple",
        "title": "您最喜欢我们产品的哪些功能？（可多选）",
        "required": false,
        "options": [
            {"label": "A", "content": "界面美观"},
            {"label": "B", "content": "操作简单"},
            {"label": "C", "content": "功能强大"},
            {"label": "D", "content": "响应快速"},
            {"label": "E", "content": "其他"}
        ]
    },
    {
        "order": 3,
        "type": "fill",
        "title": "您对我们有什么建议或意见？",
        "required": false
    }
]', 0, 0);
