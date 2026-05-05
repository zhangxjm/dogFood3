package com.calligraphy.training.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.calligraphy.training.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}