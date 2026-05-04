package com.office.supply.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.office.supply.entity.User;
import com.office.supply.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void initData() {
        log.info("========================================");
        log.info("开始初始化用户密码...");
        log.info("========================================");
        
        resetPassword("admin", "123456");
        resetPassword("user", "123456");
        
        log.info("========================================");
        log.info("用户密码初始化完成！");
        log.info("管理员账号: admin / 123456");
        log.info("普通员工账号: user / 123456");
        log.info("========================================");
    }

    private void resetPassword(String username, String rawPassword) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        User user = userMapper.selectOne(wrapper);
        
        if (user != null) {
            String encodedPassword = passwordEncoder.encode(rawPassword);
            log.info("重置用户 {} 密码为: {}", username, rawPassword);
            log.info("BCrypt加密后: {}", encodedPassword);
            user.setPassword(encodedPassword);
            userMapper.updateById(user);
            log.info("用户 {} 密码已重置成功", username);
        } else {
            log.warn("未找到用户: {}", username);
        }
    }
}
