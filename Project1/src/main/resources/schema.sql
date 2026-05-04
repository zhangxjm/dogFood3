CREATE DATABASE IF NOT EXISTS driving_school DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE driving_school;

CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    real_name VARCHAR(50) NOT NULL,
    phone VARCHAR(20),
    status INT DEFAULT 1,
    deleted INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_name VARCHAR(50) NOT NULL,
    role_code VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    status INT DEFAULT 1,
    deleted INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

CREATE TABLE IF NOT EXISTS sys_user_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    deleted INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_role (user_id, role_id),
    INDEX idx_user_id (user_id),
    INDEX idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

CREATE TABLE IF NOT EXISTS coach (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    coach_name VARCHAR(50) NOT NULL,
    coach_code VARCHAR(20) NOT NULL UNIQUE,
    gender INT DEFAULT 1,
    phone VARCHAR(20),
    id_card VARCHAR(20),
    license_type VARCHAR(50),
    license_number VARCHAR(50),
    hire_date DATE,
    status INT DEFAULT 1,
    deleted INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_coach_code (coach_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教练表';

CREATE TABLE IF NOT EXISTS training_field (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    field_name VARCHAR(100) NOT NULL,
    field_code VARCHAR(20) NOT NULL UNIQUE,
    address VARCHAR(255),
    area VARCHAR(50),
    max_capacity INT DEFAULT 0,
    description TEXT,
    status INT DEFAULT 1,
    manager_name VARCHAR(50),
    phone VARCHAR(20),
    remark TEXT,
    deleted INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_field_code (field_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='训练场表';

CREATE TABLE IF NOT EXISTS vehicle_type (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    type_name VARCHAR(50) NOT NULL,
    type_code VARCHAR(20) NOT NULL UNIQUE,
    description VARCHAR(255),
    status INT DEFAULT 1,
    deleted INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_type_code (type_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车型表';

CREATE TABLE IF NOT EXISTS student (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_code VARCHAR(20) NOT NULL UNIQUE,
    student_name VARCHAR(50) NOT NULL,
    gender INT DEFAULT 1,
    birthday DATE,
    id_card VARCHAR(20) NOT NULL,
    phone VARCHAR(20),
    email VARCHAR(100),
    address VARCHAR(255),
    vehicle_type_id BIGINT,
    coach_id BIGINT,
    enroll_date DATE,
    current_stage INT DEFAULT 1,
    status INT DEFAULT 1,
    deleted INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_student_code (student_code),
    INDEX idx_id_card (id_card),
    INDEX idx_coach_id (coach_id),
    INDEX idx_vehicle_type_id (vehicle_type_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学员表';

CREATE TABLE IF NOT EXISTS student_archive (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    id_card_front VARCHAR(255),
    id_card_back VARCHAR(255),
    photo VARCHAR(255),
    health_certificate VARCHAR(255),
    other_documents TEXT,
    deleted INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_student_id (student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学员档案表';

CREATE TABLE IF NOT EXISTS payment_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    payment_no VARCHAR(50) NOT NULL UNIQUE,
    payment_type VARCHAR(50),
    amount DECIMAL(10,2) NOT NULL,
    payment_method VARCHAR(50),
    payment_date DATE,
    remark TEXT,
    operator_id BIGINT,
    deleted INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_student_id (student_id),
    INDEX idx_payment_no (payment_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='缴费记录表';

CREATE TABLE IF NOT EXISTS exam_schedule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_type INT NOT NULL,
    exam_date DATE NOT NULL,
    exam_time VARCHAR(20),
    location VARCHAR(255),
    max_count INT DEFAULT 0,
    current_count INT DEFAULT 0,
    status INT DEFAULT 1,
    deleted INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_exam_type (exam_type),
    INDEX idx_exam_date (exam_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试排期表';

CREATE TABLE IF NOT EXISTS exam_reservation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    exam_schedule_id BIGINT NOT NULL,
    exam_type INT NOT NULL,
    reservation_date DATE,
    status INT DEFAULT 1,
    exam_result INT DEFAULT 0,
    score INT DEFAULT 0,
    remark TEXT,
    deleted INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_student_id (student_id),
    INDEX idx_exam_schedule_id (exam_schedule_id),
    INDEX idx_exam_type (exam_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试预约表';

CREATE TABLE IF NOT EXISTS practice_time_slot (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    time_slot VARCHAR(50) NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    status INT DEFAULT 1,
    deleted INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='练车时段表';

CREATE TABLE IF NOT EXISTS practice_reservation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    coach_id BIGINT NOT NULL,
    training_field_id BIGINT,
    time_slot_id BIGINT NOT NULL,
    practice_date DATE NOT NULL,
    status INT DEFAULT 1,
    remark TEXT,
    deleted INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_student_id (student_id),
    INDEX idx_coach_id (coach_id),
    INDEX idx_practice_date (practice_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='练车预约表';

CREATE TABLE IF NOT EXISTS student_attendance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    practice_reservation_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    coach_id BIGINT NOT NULL,
    practice_date DATE NOT NULL,
    check_in_time DATETIME,
    check_out_time DATETIME,
    status INT DEFAULT 0,
    remark TEXT,
    deleted INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_student_id (student_id),
    INDEX idx_coach_id (coach_id),
    INDEX idx_practice_date (practice_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学员签到表';

INSERT INTO sys_role (role_name, role_code, description, status) VALUES 
('管理员', 'ADMIN', '系统管理员，拥有所有权限', 1),
('前台操作员', 'OPERATOR', '前台操作员，负责学员报名和预约等日常操作', 1);

INSERT INTO sys_user (username, password, real_name, phone, status) VALUES 
('admin', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '超级管理员', '13800138000', 1),
('operator', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '前台操作员', '13900139000', 1);

INSERT INTO sys_user_role (user_id, role_id) VALUES 
(1, 1),
(2, 2);

INSERT INTO vehicle_type (type_name, type_code, description, status) VALUES 
('小型汽车(C1)', 'C1', '手动挡小型汽车', 1),
('小型自动挡汽车(C2)', 'C2', '自动挡小型汽车', 1),
('摩托车(E)', 'E', '普通二轮摩托车', 1),
('大型货车(B2)', 'B2', '大型货车', 1);

INSERT INTO coach (coach_name, coach_code, gender, phone, id_card, license_type, license_number, hire_date, status) VALUES 
('张教练', 'J001', 1, '13600136001', '110101198001010001', 'C1,C2', 'C12020010001', '2020-01-01', 1),
('李教练', 'J002', 1, '13600136002', '110101198505150002', 'C1,C2', 'C12020010002', '2020-03-15', 1),
('王教练', 'J003', 2, '13600136003', '110101198808200003', 'C1,C2,E', 'C12020010003', '2021-01-10', 1);

INSERT INTO training_field (field_name, field_code, address, area, max_capacity, description, status) VALUES 
('总部训练场', 'F001', '北京市朝阳区建国路88号', '5000平方米', 20, '主训练场，设备齐全', 1),
('分校区训练场', 'F002', '北京市海淀区中关村大街100号', '3000平方米', 15, '分校区训练场', 1),
('科目二专用场', 'F003', '北京市通州区开发区10号', '8000平方米', 30, '科目二考试专用训练场', 1);

INSERT INTO practice_time_slot (time_slot, start_time, end_time, status) VALUES 
('早班1(8:00-9:00)', '08:00:00', '09:00:00', 1),
('早班2(9:00-10:00)', '09:00:00', '10:00:00', 1),
('早班3(10:00-11:00)', '10:00:00', '11:00:00', 1),
('午班1(14:00-15:00)', '14:00:00', '15:00:00', 1),
('午班2(15:00-16:00)', '15:00:00', '16:00:00', 1),
('晚班1(18:00-19:00)', '18:00:00', '19:00:00', 1),
('晚班2(19:00-20:00)', '19:00:00', '20:00:00', 1);

INSERT INTO exam_schedule (exam_type, exam_date, exam_time, location, max_count, current_count, status) VALUES 
(1, '2026-05-10', '09:00', '北京市车管所科目一考场', 50, 0, 1),
(2, '2026-05-15', '08:00', '北京市通州区科目二考场', 30, 0, 1),
(3, '2026-05-20', '07:30', '北京市海淀区科目三考场', 25, 0, 1),
(4, '2026-05-25', '14:00', '北京市车管所科目四考场', 50, 0, 1);

INSERT INTO student (student_code, student_name, gender, birthday, id_card, phone, email, address, vehicle_type_id, coach_id, enroll_date, current_stage, status) VALUES 
('S20260001', '张三', 1, '1995-01-15', '110101199501150001', '13500135001', 'zhangsan@example.com', '北京市朝阳区', 1, 1, '2026-04-01', 1, 1),
('S20260002', '李四', 2, '1996-05-20', '110101199605200002', '13500135002', 'lisi@example.com', '北京市海淀区', 2, 2, '2026-04-05', 1, 1),
('S20260003', '王五', 1, '1994-11-10', '110101199411100003', '13500135003', 'wangwu@example.com', '北京市通州区', 1, 1, '2026-04-10', 2, 1);

INSERT INTO payment_record (student_id, payment_no, payment_type, amount, payment_method, payment_date, remark, operator_id) VALUES 
(1, 'P202604010001', '报名费', 5000.00, '微信支付', '2026-04-01', 'C1驾照报名费', 1),
(2, 'P202604050001', '报名费', 5500.00, '支付宝', '2026-04-05', 'C2驾照报名费', 1),
(3, 'P202604100001', '报名费', 5000.00, '现金', '2026-04-10', 'C1驾照报名费', 2);
