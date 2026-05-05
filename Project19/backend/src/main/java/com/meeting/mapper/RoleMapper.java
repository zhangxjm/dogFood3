package com.meeting.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.meeting.entity.Role;
import org.apache.ibatis.annotations.Mapper;

/**
 * 角色Mapper接口
 * 
 * @author Meeting Room System
 */
@Mapper
public interface RoleMapper extends BaseMapper<Role> {
}
