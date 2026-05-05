package com.calligraphy.training.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.calligraphy.training.entity.Permission;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PermissionMapper extends BaseMapper<Permission> {
}