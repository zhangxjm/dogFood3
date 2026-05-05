-- 教练表
CREATE TABLE IF NOT EXISTS coach (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL COMMENT '教练姓名',
    gender VARCHAR(10) COMMENT '性别',
    phone VARCHAR(20) COMMENT '联系电话',
    id_card VARCHAR(18) COMMENT '身份证号',
    license_number VARCHAR(50) COMMENT '教练证编号',
    teach_type VARCHAR(20) COMMENT '教授车型(C1/C2等)',
    status INT DEFAULT 1 COMMENT '状态:1在职 0离职',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_name (name),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教练表';

-- 车辆表
CREATE TABLE IF NOT EXISTS vehicle (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    plate_number VARCHAR(20) NOT NULL COMMENT '车牌号',
    vehicle_type VARCHAR(20) COMMENT '车辆类型(C1/C2等)',
    brand VARCHAR(50) COMMENT '品牌型号',
    purchase_date DATE COMMENT '购买日期',
    status INT DEFAULT 1 COMMENT '状态:1可用 0维修中 2报废',
    last_maintenance_date DATE COMMENT '上次维护日期',
    next_maintenance_date DATE COMMENT '下次维护日期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_plate (plate_number),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车辆表';

-- 时段表
CREATE TABLE IF NOT EXISTS time_slot (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    slot_name VARCHAR(50) NOT NULL COMMENT '时段名称',
    start_time TIME NOT NULL COMMENT '开始时间',
    end_time TIME NOT NULL COMMENT '结束时间',
    day_of_week INT COMMENT '星期几:1-7',
    is_weekend TINYINT DEFAULT 0 COMMENT '是否周末',
    status INT DEFAULT 1 COMMENT '状态:1启用 0禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_day (day_of_week)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='时段表';

-- 排班表
CREATE TABLE IF NOT EXISTS schedule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    coach_id BIGINT NOT NULL COMMENT '教练ID',
    vehicle_id BIGINT NOT NULL COMMENT '车辆ID',
    slot_id BIGINT NOT NULL COMMENT '时段ID',
    schedule_date DATE NOT NULL COMMENT '排班日期',
    max_students INT DEFAULT 4 COMMENT '最大学员数',
    current_students INT DEFAULT 0 COMMENT '当前学员数',
    status INT DEFAULT 1 COMMENT '状态:1可用 2已满 0取消',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_coach (coach_id),
    INDEX idx_vehicle (vehicle_id),
    INDEX idx_slot (slot_id),
    INDEX idx_date (schedule_date),
    UNIQUE KEY uk_coach_date_slot (coach_id, schedule_date, slot_id),
    UNIQUE KEY uk_vehicle_date_slot (vehicle_id, schedule_date, slot_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='排班表';

-- 学员表
CREATE TABLE IF NOT EXISTS student (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL COMMENT '学员姓名',
    gender VARCHAR(10) COMMENT '性别',
    phone VARCHAR(20) COMMENT '联系电话',
    id_card VARCHAR(18) COMMENT '身份证号',
    student_no VARCHAR(50) COMMENT '学员编号',
    apply_type VARCHAR(20) COMMENT '报考车型(C1/C2等)',
    status INT DEFAULT 1 COMMENT '状态:1学习中 0结业',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_name (name),
    INDEX idx_student_no (student_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学员表';

-- 预约表
CREATE TABLE IF NOT EXISTS appointment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL COMMENT '学员ID',
    schedule_id BIGINT NOT NULL COMMENT '排班ID',
    appointment_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '预约时间',
    status INT DEFAULT 1 COMMENT '状态:1已预约 2已签到 3已取消 4已完成',
    cancel_time DATETIME COMMENT '取消时间',
    cancel_reason VARCHAR(200) COMMENT '取消原因',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_student (student_id),
    INDEX idx_schedule (schedule_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

-- 车辆维护记录表
CREATE TABLE IF NOT EXISTS maintenance_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vehicle_id BIGINT NOT NULL COMMENT '车辆ID',
    maintenance_type VARCHAR(50) COMMENT '维护类型',
    maintenance_date DATE COMMENT '维护日期',
    cost DECIMAL(10,2) COMMENT '费用',
    description TEXT COMMENT '维护描述',
    next_maintenance_date DATE COMMENT '下次维护日期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_vehicle (vehicle_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车辆维护记录表';