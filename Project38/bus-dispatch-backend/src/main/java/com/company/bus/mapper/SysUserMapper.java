package com.company.bus.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.bus.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
    
    @Select("SELECT DISTINCT p.permission_code FROM sys_user u " +
            "LEFT JOIN sys_user_role ur ON u.id = ur.user_id " +
            "LEFT JOIN sys_role r ON ur.role_id = r.id " +
            "LEFT JOIN sys_role_permission rp ON r.id = rp.role_id " +
            "LEFT JOIN sys_permission p ON rp.permission_id = p.id " +
            "WHERE u.id = #{userId} AND u.deleted = 0 AND r.deleted = 0 AND p.deleted = 0 AND p.permission_code IS NOT NULL")
    List<String> selectPermissionsByUserId(@Param("userId") Long userId);
    
    @Select("SELECT r.role_code FROM sys_user u " +
            "LEFT JOIN sys_user_role ur ON u.id = ur.user_id " +
            "LEFT JOIN sys_role r ON ur.role_id = r.id " +
            "WHERE u.id = #{userId} AND u.deleted = 0 AND r.deleted = 0")
    List<String> selectRolesByUserId(@Param("userId") Long userId);
}
