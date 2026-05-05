package com.billiard.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.billiard.dto.LoginDTO;
import com.billiard.dto.LoginResultDTO;
import com.billiard.entity.User;

public interface UserService extends IService<User> {
    
    LoginResultDTO login(LoginDTO loginDTO);
    
    User getByUsername(String username);
    
    Page<User> pageUser(Integer current, Integer size, String username, String role);
    
    boolean createUser(User user);
    
    boolean updateUser(User user);
    
    boolean resetPassword(Long userId, String newPassword);
}
