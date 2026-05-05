package com.meeting.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.meeting.common.PageResult;
import com.meeting.dto.UserDTO;
import com.meeting.entity.User;
import com.meeting.exception.BusinessException;
import com.meeting.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户服务
 * 
 * @author Meeting Room System
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    /**
     * 分页查询用户列表
     */
    public PageResult<User> list(Integer pageNum, Integer pageSize, String keyword, Integer status) {
        Page<User> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(User::getUsername, keyword)
                   .or().like(User::getRealName, keyword)
                   .or().like(User::getDepartment, keyword);
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        wrapper.orderByDesc(User::getCreateTime);
        
        Page<User> result = userMapper.selectPage(page, wrapper);
        
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    /**
     * 根据ID获取用户详情
     */
    public User getById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return user;
    }

    /**
     * 新增用户
     */
    @Transactional
    public void add(UserDTO dto) {
        User existing = userMapper.selectByUsername(dto.getUsername());
        if (existing != null) {
            throw new BusinessException("用户名已存在");
        }
        
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword() != null ? dto.getPassword() : "123456"));
        user.setRealName(dto.getRealName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setDepartment(dto.getDepartment());
        user.setStatus(1);
        
        userMapper.insert(user);
        log.info("新增用户: {}", dto.getUsername());
    }

    /**
     * 更新用户
     */
    @Transactional
    public void update(Long id, UserDTO dto) {
        User user = getById(id);
        
        if (!user.getUsername().equals(dto.getUsername())) {
            User existing = userMapper.selectByUsername(dto.getUsername());
            if (existing != null) {
                throw new BusinessException("用户名已存在");
            }
        }
        
        user.setUsername(dto.getUsername());
        user.setRealName(dto.getRealName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setDepartment(dto.getDepartment());
        
        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        
        userMapper.updateById(user);
        log.info("更新用户: {}", dto.getUsername());
    }

    /**
     * 删除用户
     */
    @Transactional
    public void delete(Long id) {
        User user = getById(id);
        if ("admin".equals(user.getUsername())) {
            throw new BusinessException("不能删除管理员账号");
        }
        userMapper.deleteById(id);
        log.info("删除用户: {}", user.getUsername());
    }

    /**
     * 更新用户状态
     */
    @Transactional
    public void updateStatus(Long id, Integer status) {
        User user = getById(id);
        if ("admin".equals(user.getUsername())) {
            throw new BusinessException("不能禁用管理员账号");
        }
        user.setStatus(status);
        userMapper.updateById(user);
        log.info("更新用户状态: {} -> {}", user.getUsername(), status);
    }

    /**
     * 重置密码
     */
    @Transactional
    public void resetPassword(Long id) {
        User user = getById(id);
        user.setPassword(passwordEncoder.encode("123456"));
        userMapper.updateById(user);
        log.info("重置密码: {}", user.getUsername());
    }
}
