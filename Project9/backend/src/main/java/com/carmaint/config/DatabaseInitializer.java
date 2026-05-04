package com.carmaint.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;

@Slf4j
@Component
@RequiredArgsConstructor
public class DatabaseInitializer implements ApplicationRunner {

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    @Value("${app.db.auto-init:false}")
    private boolean autoInit;

    @Override
    public void run(ApplicationArguments args) {
        if (autoInit) {
            initializeDatabase();
        } else {
            checkDatabaseConnection();
        }
    }

    private void checkDatabaseConnection() {
        try (Connection conn = dataSource.getConnection()) {
            log.info("数据库连接成功: {}", conn.getMetaData().getURL());
            verifyTables();
        } catch (SQLException e) {
            log.warn("数据库连接检查失败: {}", e.getMessage());
            log.info("如果数据库未初始化，请设置 app.db.auto-init=true 自动初始化");
        }
    }

    private void verifyTables() {
        try {
            jdbcTemplate.queryForObject("SELECT COUNT(*) FROM car_brand", Integer.class);
            log.info("数据库表结构验证通过");
        } catch (Exception e) {
            log.warn("数据库表可能不存在: {}", e.getMessage());
        }
    }

    private void initializeDatabase() {
        log.info("开始检查数据库初始化状态...");
        
        try {
            verifyTables();
            log.info("数据库已初始化完成");
        } catch (Exception e) {
            log.warn("数据库表不存在，开始初始化...");
            try {
                executeSqlScript("db/schema.sql");
                executeSqlScript("db/data.sql");
                log.info("数据库初始化完成");
            } catch (Exception ex) {
                log.error("数据库初始化失败: {}", ex.getMessage());
            }
        }
    }

    private void executeSqlScript(String path) {
        log.info("执行SQL脚本: {}", path);
        try {
            ClassPathResource resource = new ClassPathResource(path);
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
                
                StringBuilder sql = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty() || line.startsWith("--") || line.startsWith("/*")) {
                        continue;
                    }
                    
                    sql.append(line);
                    
                    if (line.endsWith(";")) {
                        String statement = sql.toString().trim();
                        if (!statement.isEmpty()) {
                            try {
                                if (statement.startsWith("USE ") || 
                                    statement.startsWith("CREATE DATABASE ") ||
                                    statement.startsWith("CREATE TABLE IF NOT EXISTS employee")) {
                                    log.debug("跳过语句: {}", statement.substring(0, Math.min(50, statement.length())));
                                } else {
                                    jdbcTemplate.execute(statement);
                                }
                            } catch (Exception e) {
                                log.debug("执行SQL失败（可能已存在）: {}", e.getMessage());
                            }
                        }
                        sql.setLength(0);
                    }
                }
            }
        } catch (Exception e) {
            log.error("执行SQL脚本失败: {} - {}", path, e.getMessage());
        }
    }
}
