package com.employee.training.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.employee.training.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
