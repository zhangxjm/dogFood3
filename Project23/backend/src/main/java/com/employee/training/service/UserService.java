package com.employee.training.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.employee.training.entity.User;

public interface UserService extends IService<User> {
    
    User getByUsername(String username);
    
    boolean checkPassword(User user, String rawPassword);
    
    String encryptPassword(String rawPassword);
    
    void register(User user);
    
    User getCurrentUser();
}
