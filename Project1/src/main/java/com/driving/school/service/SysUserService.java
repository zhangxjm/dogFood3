package com.driving.school.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.driving.school.entity.SysUser;

public interface SysUserService extends IService<SysUser> {
    
    SysUser findByUsername(String username);
}
