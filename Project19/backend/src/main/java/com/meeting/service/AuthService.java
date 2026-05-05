package com.meeting.service;

import com.meeting.dto.LoginDTO;
import com.meeting.entity.User;
import com.meeting.exception.BusinessException;
import com.meeting.mapper.UserMapper;
import com.meeting.security.JwtTokenUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 认证服务
 * 
 * @author Meeting Room System
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenUtil jwtTokenUtil;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    /**
     * 用户登录
     */
    public Map<String, Object> login(LoginDTO loginDTO) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDTO.getUsername(), loginDTO.getPassword())
        );
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = jwtTokenUtil.generateToken(loginDTO.getUsername());
        
        User user = userMapper.selectByUsername(loginDTO.getUsername());
        List<String> roles = userMapper.selectRoleCodesByUserId(user.getId());
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);
        result.put("roles", roles);
        
        log.info("用户登录成功: {}", loginDTO.getUsername());
        return result;
    }

    /**
     * 获取当前登录用户
     */
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BusinessException("用户未登录");
        }
        String username = authentication.getName();
        return userMapper.selectByUsername(username);
    }

    /**
     * 获取当前用户ID
     */
    public Long getCurrentUserId() {
        User user = getCurrentUser();
        return user.getId();
    }

    /**
     * 检查当前用户是否有管理员权限
     */
    public boolean isAdmin() {
        User user = getCurrentUser();
        List<String> roles = userMapper.selectRoleCodesByUserId(user.getId());
        return roles.contains("ADMIN");
    }

    /**
     * 检查当前用户是否有审批权限
     */
    public boolean hasApprovalPermission() {
        User user = getCurrentUser();
        List<String> roles = userMapper.selectRoleCodesByUserId(user.getId());
        return roles.contains("ADMIN") || roles.contains("MANAGER");
    }

    /**
     * 修改密码
     */
    @Transactional
    public void changePassword(String oldPassword, String newPassword) {
        User user = getCurrentUser();
        
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
        
        log.info("用户修改密码成功: {}", user.getUsername());
    }
}
