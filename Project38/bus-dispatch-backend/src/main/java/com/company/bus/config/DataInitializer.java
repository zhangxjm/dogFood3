package com.company.bus.config;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

@Slf4j
@Component
public class DataInitializer {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostConstruct
    public void init() {
        log.info("开始初始化数据...");
        try {
            if (!tableExists("sys_user")) {
                initAllTables();
                initAllData();
                log.info("数据初始化完成");
            } else {
                log.info("数据库表已存在，跳过初始化");
                checkAndFixData();
            }
        } catch (Exception e) {
            log.error("数据初始化失败: {}", e.getMessage(), e);
        }
    }

    private boolean tableExists(String tableName) {
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                 "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = '" + tableName + "'")) {
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            log.warn("检查表是否存在失败: {}", tableName);
        }
        return false;
    }

    private void checkAndFixData() {
        try {
            Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM sys_user", Integer.class);
            if (count == null || count == 0) {
                log.info("用户表为空，开始初始化基础数据...");
                initAllData();
            }
        } catch (Exception e) {
            log.warn("检查数据失败: {}", e.getMessage());
        }
    }

    private void initAllTables() {
        log.info("创建数据库表...");
        
        jdbcTemplate.execute("""
            CREATE TABLE sys_user (
                id BIGINT PRIMARY KEY AUTO_INCREMENT,
                username VARCHAR(50) NOT NULL UNIQUE,
                password VARCHAR(255) NOT NULL,
                real_name VARCHAR(50),
                phone VARCHAR(20),
                email VARCHAR(100),
                department VARCHAR(100),
                status INT DEFAULT 1,
                create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                deleted TINYINT DEFAULT 0
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
        """);

        jdbcTemplate.execute("""
            CREATE TABLE sys_role (
                id BIGINT PRIMARY KEY AUTO_INCREMENT,
                role_name VARCHAR(50) NOT NULL,
                role_code VARCHAR(50) NOT NULL UNIQUE,
                description VARCHAR(255),
                status INT DEFAULT 1,
                create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                deleted TINYINT DEFAULT 0
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
        """);

        jdbcTemplate.execute("""
            CREATE TABLE sys_user_role (
                id BIGINT PRIMARY KEY AUTO_INCREMENT,
                user_id BIGINT NOT NULL,
                role_id BIGINT NOT NULL,
                create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                UNIQUE KEY uk_user_role (user_id, role_id)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
        """);

        jdbcTemplate.execute("""
            CREATE TABLE sys_permission (
                id BIGINT PRIMARY KEY AUTO_INCREMENT,
                parent_id BIGINT DEFAULT 0,
                permission_name VARCHAR(100) NOT NULL,
                permission_code VARCHAR(100),
                permission_type INT DEFAULT 1,
                path VARCHAR(255),
                component VARCHAR(255),
                icon VARCHAR(100),
                sort INT DEFAULT 0,
                status INT DEFAULT 1,
                create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                deleted TINYINT DEFAULT 0
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
        """);

        jdbcTemplate.execute("""
            CREATE TABLE sys_role_permission (
                id BIGINT PRIMARY KEY AUTO_INCREMENT,
                role_id BIGINT NOT NULL,
                permission_id BIGINT NOT NULL,
                create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                UNIQUE KEY uk_role_permission (role_id, permission_id)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
        """);

        jdbcTemplate.execute("""
            CREATE TABLE bus_vehicle (
                id BIGINT PRIMARY KEY AUTO_INCREMENT,
                plate_number VARCHAR(20) NOT NULL UNIQUE,
                vehicle_type VARCHAR(50),
                vehicle_model VARCHAR(100),
                brand VARCHAR(50),
                color VARCHAR(20),
                buy_date DATE,
                mileage BIGINT DEFAULT 0,
                fuel_capacity DECIMAL(10,2),
                status INT DEFAULT 1,
                image_url VARCHAR(255),
                remark VARCHAR(500),
                create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                deleted TINYINT DEFAULT 0
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
        """);

        jdbcTemplate.execute("""
            CREATE TABLE bus_dispatch_request (
                id BIGINT PRIMARY KEY AUTO_INCREMENT,
                request_no VARCHAR(50) NOT NULL UNIQUE,
                applicant_id BIGINT NOT NULL,
                applicant_name VARCHAR(50),
                department VARCHAR(100),
                vehicle_id BIGINT,
                plate_number VARCHAR(20),
                start_time DATETIME NOT NULL,
                end_time DATETIME NOT NULL,
                purpose VARCHAR(500) NOT NULL,
                start_place VARCHAR(200),
                end_place VARCHAR(200),
                passengers INT DEFAULT 1,
                status INT DEFAULT 0,
                current_approver_id BIGINT,
                reject_reason VARCHAR(500),
                create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                deleted TINYINT DEFAULT 0
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
        """);

        jdbcTemplate.execute("""
            CREATE TABLE bus_approval_record (
                id BIGINT PRIMARY KEY AUTO_INCREMENT,
                request_id BIGINT NOT NULL,
                approver_id BIGINT NOT NULL,
                approver_name VARCHAR(50),
                approval_action INT,
                approval_comment VARCHAR(500),
                approval_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                create_time DATETIME DEFAULT CURRENT_TIMESTAMP
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
        """);

        jdbcTemplate.execute("""
            CREATE TABLE bus_usage_record (
                id BIGINT PRIMARY KEY AUTO_INCREMENT,
                request_id BIGINT NOT NULL,
                vehicle_id BIGINT NOT NULL,
                plate_number VARCHAR(20),
                driver_id BIGINT,
                driver_name VARCHAR(50),
                start_mileage BIGINT,
                end_mileage BIGINT,
                actual_start_time DATETIME,
                actual_end_time DATETIME,
                purpose VARCHAR(500),
                start_place VARCHAR(200),
                end_place VARCHAR(200),
                remark VARCHAR(500),
                create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                deleted TINYINT DEFAULT 0
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
        """);

        jdbcTemplate.execute("""
            CREATE TABLE bus_fuel_record (
                id BIGINT PRIMARY KEY AUTO_INCREMENT,
                vehicle_id BIGINT NOT NULL,
                plate_number VARCHAR(20),
                usage_record_id BIGINT,
                fuel_type VARCHAR(20),
                fuel_amount DECIMAL(10,2) NOT NULL,
                unit_price DECIMAL(10,2),
                total_amount DECIMAL(10,2),
                mileage BIGINT,
                fuel_station VARCHAR(100),
                operator_id BIGINT,
                operator_name VARCHAR(50),
                remark VARCHAR(500),
                create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                deleted TINYINT DEFAULT 0
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
        """);

        jdbcTemplate.execute("""
            CREATE TABLE bus_maintenance_record (
                id BIGINT PRIMARY KEY AUTO_INCREMENT,
                vehicle_id BIGINT NOT NULL,
                plate_number VARCHAR(20),
                maintenance_type INT NOT NULL,
                maintenance_date DATE,
                mileage BIGINT,
                cost DECIMAL(10,2),
                maintenance_unit VARCHAR(100),
                content VARCHAR(1000),
                parts VARCHAR(500),
                operator_id BIGINT,
                operator_name VARCHAR(50),
                next_maintenance_date DATE,
                next_maintenance_mileage BIGINT,
                remark VARCHAR(500),
                create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                deleted TINYINT DEFAULT 0
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
        """);

        jdbcTemplate.execute("""
            CREATE TABLE sys_operation_log (
                id BIGINT PRIMARY KEY AUTO_INCREMENT,
                user_id BIGINT,
                username VARCHAR(50),
                module VARCHAR(50),
                operation VARCHAR(50),
                method VARCHAR(255),
                request_url VARCHAR(500),
                request_method VARCHAR(10),
                request_params TEXT,
                response_result TEXT,
                status INT,
                error_msg TEXT,
                ip VARCHAR(50),
                location VARCHAR(100),
                browser VARCHAR(100),
                os VARCHAR(100),
                execute_time BIGINT,
                create_time DATETIME DEFAULT CURRENT_TIMESTAMP
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
        """);
    }

    private void initAllData() {
        log.info("初始化基础数据...");
        
        jdbcTemplate.update("INSERT INTO sys_role (role_name, role_code, description) VALUES (?, ?, ?)", 
            "超级管理员", "ADMIN", "系统超级管理员");
        jdbcTemplate.update("INSERT INTO sys_role (role_name, role_code, description) VALUES (?, ?, ?)", 
            "审批员", "APPROVER", "审批员");
        jdbcTemplate.update("INSERT INTO sys_role (role_name, role_code, description) VALUES (?, ?, ?)", 
            "普通用户", "USER", "普通用户");

        String encodedPassword = passwordEncoder.encode("123456");
        
        jdbcTemplate.update("INSERT INTO sys_user (username, password, real_name, phone, department, status) VALUES (?, ?, ?, ?, ?, ?)",
            "admin", encodedPassword, "管理员", "13800138001", "综合部", 1);
        jdbcTemplate.update("INSERT INTO sys_user (username, password, real_name, phone, department, status) VALUES (?, ?, ?, ?, ?, ?)",
            "approver", encodedPassword, "张审批", "13800138002", "综合部", 1);
        jdbcTemplate.update("INSERT INTO sys_user (username, password, real_name, phone, department, status) VALUES (?, ?, ?, ?, ?, ?)",
            "user1", encodedPassword, "李员工", "13800138003", "市场部", 1);

        jdbcTemplate.update("INSERT INTO sys_user_role (user_id, role_id) VALUES (?, ?)", 1, 1);
        jdbcTemplate.update("INSERT INTO sys_user_role (user_id, role_id) VALUES (?, ?)", 2, 2);
        jdbcTemplate.update("INSERT INTO sys_user_role (user_id, role_id) VALUES (?, ?)", 3, 3);

        insertPermission(0L, "车辆管理", "vehicle", 1, "/vehicle", "Layout", "car", 1);
        insertPermission(1L, "车辆列表", "vehicle:list", 1, "/vehicle/list", "vehicle/index", "list", 1);
        insertPermission(1L, "新增车辆", "vehicle:add", 2, null, null, null, 1);
        insertPermission(1L, "编辑车辆", "vehicle:edit", 2, null, null, null, 2);
        insertPermission(1L, "删除车辆", "vehicle:delete", 2, null, null, null, 3);
        
        insertPermission(0L, "调度管理", "dispatch", 1, "/dispatch", "Layout", "calendar", 2);
        insertPermission(6L, "我的申请", "dispatch:my", 1, "/dispatch/my", "dispatch/my", "document", 1);
        insertPermission(6L, "待我审批", "dispatch:approve", 1, "/dispatch/approve", "dispatch/approve", "check", 2);
        insertPermission(6L, "所有申请", "dispatch:all", 1, "/dispatch/all", "dispatch/all", "list", 3);
        
        insertPermission(0L, "使用记录", "usage", 1, "/usage", "Layout", "document", 3);
        insertPermission(11L, "使用记录列表", "usage:list", 1, "/usage/list", "usage/index", "list", 1);
        
        insertPermission(0L, "油耗管理", "fuel", 1, "/fuel", "Layout", "oil", 4);
        insertPermission(13L, "油耗记录", "fuel:list", 1, "/fuel/list", "fuel/index", "list", 1);
        
        insertPermission(0L, "维保管理", "maintenance", 1, "/maintenance", "Layout", "tools", 5);
        insertPermission(15L, "维保记录", "maintenance:list", 1, "/maintenance/list", "maintenance/index", "list", 1);
        
        insertPermission(0L, "系统管理", "system", 1, "/system", "Layout", "setting", 6);
        insertPermission(17L, "用户管理", "system:user", 1, "/system/user", "system/user", "user", 1);
        insertPermission(17L, "操作日志", "system:log", 1, "/system/log", "system/log", "log", 2);

        insertVehicle("京A12345", "轿车", "帕萨特", "大众", "黑色", "2022-01-15", 50000L, 60);
        insertVehicle("京A23456", "SUV", "CR-V", "本田", "白色", "2022-03-20", 35000L, 58);
        insertVehicle("京A34567", "商务车", "GL8", "别克", "黑色", "2021-06-10", 80000L, 77);
        insertVehicle("京A45678", "轿车", "迈腾", "大众", "灰色", "2023-02-05", 15000L, 70);
    }
    
    private void insertPermission(Long parentId, String name, String code, Integer type, 
                                  String path, String component, String icon, Integer sort) {
        jdbcTemplate.update(
            "INSERT INTO sys_permission (parent_id, permission_name, permission_code, permission_type, path, component, icon, sort, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
            parentId, name, code, type, path, component, icon, sort, 1
        );
    }
    
    private void insertVehicle(String plateNumber, String type, String model, String brand, 
                               String color, String buyDate, Long mileage, Integer fuelCapacity) {
        jdbcTemplate.update(
            "INSERT INTO bus_vehicle (plate_number, vehicle_type, vehicle_model, brand, color, buy_date, mileage, fuel_capacity, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
            plateNumber, type, model, brand, color, java.sql.Date.valueOf(buyDate), 
            mileage, java.math.BigDecimal.valueOf(fuelCapacity), 1
        );
    }
}
