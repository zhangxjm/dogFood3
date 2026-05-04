package com.driving.school.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.driving.school.entity.SysRole;

import java.util.List;

public interface SysRoleService extends IService<SysRole> {
    
    List<SysRole> findRolesByUserId(Long userId);
}
