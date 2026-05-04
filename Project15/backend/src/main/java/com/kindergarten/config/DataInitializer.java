package com.kindergarten.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.kindergarten.entity.User;
import com.kindergarten.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Order(1)
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        log.info("开始检查系统初始化数据...");
        
        initAdminUser();
        
        log.info("系统初始化数据检查完成");
    }

    private void initAdminUser() {
        User admin = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, "admin")
                        .eq(User::getDeleted, 0)
        );

        if (admin == null) {
            log.info("创建默认管理员账户...");
            User newAdmin = new User();
            newAdmin.setUsername("admin");
            newAdmin.setPassword(passwordEncoder.encode("123456"));
            newAdmin.setRealName("管理员");
            newAdmin.setPhone("13800138000");
            newAdmin.setRole(0);
            newAdmin.setStatus(1);
            newAdmin.setDeleted(0);
            userMapper.insert(newAdmin);
            log.info("默认管理员账户创建成功: admin / 123456");
        } else {
            log.info("管理员账户已存在，跳过创建");
        }

        initTestUser("teacher1", "张老师", 1, "13800138001");
        initTestUser("teacher2", "李老师", 1, "13800138002");
        initTestUser("parent1", "王爸爸", 2, "13800138003");
        initTestUser("parent2", "刘妈妈", 2, "13800138004");
    }

    private void initTestUser(String username, String realName, Integer role, String phone) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, username)
                        .eq(User::getDeleted, 0)
        );

        if (user == null) {
            log.info("创建测试用户: {}", username);
            User newUser = new User();
            newUser.setUsername(username);
            newUser.setPassword(passwordEncoder.encode("123456"));
            newUser.setRealName(realName);
            newUser.setPhone(phone);
            newUser.setRole(role);
            newUser.setStatus(1);
            newUser.setDeleted(0);
            userMapper.insert(newUser);
            log.info("测试用户创建成功: {} / 123456", username);
        }
    }
}