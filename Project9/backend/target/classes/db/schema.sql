-- 创建数据库
CREATE DATABASE IF NOT EXISTS carmaint DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE carmaint;

-- 车型品牌表
CREATE TABLE IF NOT EXISTS car_brand (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    brand_name VARCHAR(50) NOT NULL COMMENT '品牌名称',
    brand_logo VARCHAR(255) COMMENT '品牌Logo',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态 0禁用 1启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_brand_name (brand_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车型品牌表';

-- 车系型号表
CREATE TABLE IF NOT EXISTS car_model (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    brand_id BIGINT NOT NULL COMMENT '品牌ID',
    model_name VARCHAR(100) NOT NULL COMMENT '型号名称',
    model_year VARCHAR(20) COMMENT '年款',
    displacement VARCHAR(20) COMMENT '排量',
    fuel_type VARCHAR(20) COMMENT '燃油类型',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态 0禁用 1启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_brand_id (brand_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车系型号表';

-- 车主表
CREATE TABLE IF NOT EXISTS car_owner (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    owner_name VARCHAR(50) NOT NULL COMMENT '车主姓名',
    phone VARCHAR(20) NOT NULL COMMENT '联系电话',
    id_card VARCHAR(18) COMMENT '身份证号',
    address VARCHAR(255) COMMENT '地址',
    remark TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车主表';

-- 车辆档案表
CREATE TABLE IF NOT EXISTS vehicle (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    owner_id BIGINT NOT NULL COMMENT '车主ID',
    brand_id BIGINT NOT NULL COMMENT '品牌ID',
    model_id BIGINT NOT NULL COMMENT '型号ID',
    plate_number VARCHAR(20) NOT NULL COMMENT '车牌号',
    vin VARCHAR(50) COMMENT '车架号',
    engine_number VARCHAR(50) COMMENT '发动机号',
    register_date DATE COMMENT '上牌日期',
    mileage INT DEFAULT 0 COMMENT '当前里程(km)',
    last_maintain_date DATE COMMENT '上次保养日期',
    next_maintain_date DATE COMMENT '下次保养日期',
    next_maintain_mileage INT DEFAULT 0 COMMENT '下次保养里程',
    insurance_expire_date DATE COMMENT '保险到期日期',
    remark TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    UNIQUE INDEX uk_plate_number (plate_number),
    INDEX idx_owner_id (owner_id),
    INDEX idx_next_maintain_date (next_maintain_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车辆档案表';

-- 维修项目表
CREATE TABLE IF NOT EXISTS repair_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    item_name VARCHAR(100) NOT NULL COMMENT '项目名称',
    item_type VARCHAR(50) COMMENT '项目类型',
    unit VARCHAR(20) COMMENT '单位',
    price DECIMAL(10,2) DEFAULT 0.00 COMMENT '单价',
    cost_price DECIMAL(10,2) DEFAULT 0.00 COMMENT '成本价',
    description TEXT COMMENT '项目描述',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态 0禁用 1启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_item_type (item_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维修项目表';

-- 配件分类表
CREATE TABLE IF NOT EXISTS parts_category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(50) NOT NULL COMMENT '分类名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父级ID',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态 0禁用 1启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配件分类表';

-- 配件库存表
CREATE TABLE IF NOT EXISTS parts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_id BIGINT NOT NULL COMMENT '分类ID',
    parts_code VARCHAR(50) COMMENT '配件编码',
    parts_name VARCHAR(100) NOT NULL COMMENT '配件名称',
    specification VARCHAR(100) COMMENT '规格型号',
    unit VARCHAR(20) COMMENT '单位',
    stock_quantity INT DEFAULT 0 COMMENT '库存数量',
    min_stock INT DEFAULT 0 COMMENT '最低库存',
    max_stock INT DEFAULT 0 COMMENT '最高库存',
    sale_price DECIMAL(10,2) DEFAULT 0.00 COMMENT '销售价',
    cost_price DECIMAL(10,2) DEFAULT 0.00 COMMENT '成本价',
    supplier VARCHAR(100) COMMENT '供应商',
    remark TEXT COMMENT '备注',
    status TINYINT DEFAULT 1 COMMENT '状态 0禁用 1启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_category_id (category_id),
    INDEX idx_parts_code (parts_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配件库存表';

-- 保养套餐表
CREATE TABLE IF NOT EXISTS maintain_package (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    package_name VARCHAR(100) NOT NULL COMMENT '套餐名称',
    package_type VARCHAR(50) COMMENT '套餐类型',
    mileage_interval INT DEFAULT 5000 COMMENT '保养间隔里程',
    time_interval INT DEFAULT 6 COMMENT '保养间隔月份',
    price DECIMAL(10,2) DEFAULT 0.00 COMMENT '套餐价格',
    description TEXT COMMENT '套餐描述',
    include_items TEXT COMMENT '包含项目(JSON数组)',
    include_parts TEXT COMMENT '包含配件(JSON数组)',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态 0禁用 1启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='保养套餐表';

-- 员工表
CREATE TABLE IF NOT EXISTS employee (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    emp_no VARCHAR(20) NOT NULL COMMENT '员工编号',
    emp_name VARCHAR(50) NOT NULL COMMENT '员工姓名',
    phone VARCHAR(20) COMMENT '联系电话',
    position VARCHAR(50) COMMENT '职位',
    department VARCHAR(50) COMMENT '部门',
    username VARCHAR(50) NOT NULL COMMENT '登录账号',
    password VARCHAR(255) NOT NULL COMMENT '登录密码',
    role VARCHAR(20) DEFAULT 'employee' COMMENT '角色 admin/employee',
    status TINYINT DEFAULT 1 COMMENT '状态 0禁用 1启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    UNIQUE INDEX uk_username (username),
    UNIQUE INDEX uk_emp_no (emp_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工表';

-- 维修工单状态枚举: PENDING(待处理), ASSIGNED(已派工), IN_PROGRESS(维修中), COMPLETED(已完工), SETTLED(已结算), CANCELLED(已取消)

-- 维修工单表
CREATE TABLE IF NOT EXISTS repair_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(30) NOT NULL COMMENT '工单号',
    vehicle_id BIGINT NOT NULL COMMENT '车辆ID',
    owner_id BIGINT NOT NULL COMMENT '车主ID',
    arrive_time DATETIME NOT NULL COMMENT '到店时间',
    order_type VARCHAR(20) DEFAULT 'REPAIR' COMMENT '工单类型 REPAIR维修 MAINTAIN保养',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '工单状态',
    mileage INT DEFAULT 0 COMMENT '进厂里程',
    fuel_level VARCHAR(20) COMMENT '油量',
    fault_description TEXT COMMENT '故障描述',
    customer_request TEXT COMMENT '客户要求',
    assign_emp_id BIGINT COMMENT '派工员工ID',
    assign_time DATETIME COMMENT '派工时间',
    complete_time DATETIME COMMENT '完工时间',
    settle_time DATETIME COMMENT '结算时间',
    total_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '总金额',
    discount_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '优惠金额',
    actual_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '实收金额',
    payment_method VARCHAR(20) COMMENT '支付方式',
    remark TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    UNIQUE INDEX uk_order_no (order_no),
    INDEX idx_vehicle_id (vehicle_id),
    INDEX idx_owner_id (owner_id),
    INDEX idx_status (status),
    INDEX idx_arrive_time (arrive_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维修工单表';

-- 工单维修项目明细表
CREATE TABLE IF NOT EXISTS order_repair_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL COMMENT '工单ID',
    repair_item_id BIGINT COMMENT '维修项目ID',
    item_name VARCHAR(100) NOT NULL COMMENT '项目名称',
    unit VARCHAR(20) COMMENT '单位',
    quantity INT DEFAULT 1 COMMENT '数量',
    unit_price DECIMAL(10,2) DEFAULT 0.00 COMMENT '单价',
    total_price DECIMAL(10,2) DEFAULT 0.00 COMMENT '金额',
    work_hours DECIMAL(5,1) DEFAULT 0.0 COMMENT '工时',
    work_hour_fee DECIMAL(10,2) DEFAULT 0.00 COMMENT '工时费',
    emp_id BIGINT COMMENT '施工员工ID',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态',
    remark TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工单维修项目明细表';

-- 工单配件明细表
CREATE TABLE IF NOT EXISTS order_parts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL COMMENT '工单ID',
    parts_id BIGINT COMMENT '配件ID',
    parts_code VARCHAR(50) COMMENT '配件编码',
    parts_name VARCHAR(100) NOT NULL COMMENT '配件名称',
    specification VARCHAR(100) COMMENT '规格型号',
    unit VARCHAR(20) COMMENT '单位',
    quantity INT DEFAULT 1 COMMENT '数量',
    unit_price DECIMAL(10,2) DEFAULT 0.00 COMMENT '销售单价',
    cost_price DECIMAL(10,2) DEFAULT 0.00 COMMENT '成本单价',
    total_price DECIMAL(10,2) DEFAULT 0.00 COMMENT '金额',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态',
    remark TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工单配件明细表';

-- 维修记录表(历史记录)
CREATE TABLE IF NOT EXISTS repair_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL COMMENT '工单ID',
    order_no VARCHAR(30) NOT NULL COMMENT '工单号',
    vehicle_id BIGINT NOT NULL COMMENT '车辆ID',
    plate_number VARCHAR(20) NOT NULL COMMENT '车牌号',
    owner_name VARCHAR(50) COMMENT '车主姓名',
    order_type VARCHAR(20) COMMENT '工单类型',
    repair_date DATE NOT NULL COMMENT '维修日期',
    mileage INT DEFAULT 0 COMMENT '维修里程',
    repair_items TEXT COMMENT '维修项目(JSON)',
    parts_used TEXT COMMENT '使用配件(JSON)',
    total_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '总金额',
    actual_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '实收金额',
    remark TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_vehicle_id (vehicle_id),
    INDEX idx_repair_date (repair_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维修记录表';

-- 保养提醒表
CREATE TABLE IF NOT EXISTS maintain_reminder (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vehicle_id BIGINT NOT NULL COMMENT '车辆ID',
    reminder_type VARCHAR(20) NOT NULL COMMENT '提醒类型 MILEAGE里程 TIME时间 INSURANCE保险',
    remind_date DATE COMMENT '提醒日期',
    remind_mileage INT COMMENT '提醒里程',
    current_mileage INT COMMENT '当前里程',
    status TINYINT DEFAULT 0 COMMENT '状态 0未提醒 1已提醒 2已处理',
    remind_time DATETIME COMMENT '提醒时间',
    remark TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_vehicle_id (vehicle_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='保养提醒表';

-- 操作日志表
CREATE TABLE IF NOT EXISTS operation_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    module VARCHAR(50) COMMENT '模块',
    operation VARCHAR(100) COMMENT '操作',
    method VARCHAR(200) COMMENT '方法',
    request_method VARCHAR(10) COMMENT '请求方式',
    request_url VARCHAR(255) COMMENT '请求URL',
    request_params TEXT COMMENT '请求参数',
    response_result TEXT COMMENT '响应结果',
    oper_emp_id BIGINT COMMENT '操作人ID',
    oper_emp_name VARCHAR(50) COMMENT '操作人姓名',
    oper_ip VARCHAR(50) COMMENT '操作IP',
    oper_location VARCHAR(100) COMMENT '操作地点',
    status TINYINT DEFAULT 1 COMMENT '状态 0失败 1成功',
    error_msg TEXT COMMENT '错误信息',
    cost_time BIGINT COMMENT '耗时(ms)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_create_time (create_time),
    INDEX idx_oper_emp_id (oper_emp_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 库存变动记录表
CREATE TABLE IF NOT EXISTS stock_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    parts_id BIGINT NOT NULL COMMENT '配件ID',
    parts_name VARCHAR(100) COMMENT '配件名称',
    record_type VARCHAR(20) NOT NULL COMMENT '变动类型 IN入库 OUT出库 ADJUST调整 RETURN退货',
    quantity INT NOT NULL COMMENT '变动数量',
    before_quantity INT COMMENT '变动前数量',
    after_quantity INT COMMENT '变动后数量',
    unit_price DECIMAL(10,2) COMMENT '单价',
    total_amount DECIMAL(10,2) COMMENT '总金额',
    order_id BIGINT COMMENT '关联工单ID',
    supplier VARCHAR(100) COMMENT '供应商',
    remark TEXT COMMENT '备注',
    oper_emp_id BIGINT COMMENT '操作人ID',
    oper_emp_name VARCHAR(50) COMMENT '操作人姓名',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_parts_id (parts_id),
    INDEX idx_record_type (record_type),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存变动记录表';
