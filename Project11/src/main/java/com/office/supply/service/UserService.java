package com.office.supply.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.office.supply.entity.User;
import java.util.List;

public interface UserService extends IService<User> {
    
    User getByUsername(String username);
    
    List<String> getRoleCodesByUserId(Long userId);
    
    boolean isAdmin(Long userId);
}