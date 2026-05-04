package com.kindergarten.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.kindergarten.entity.Child;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ChildMapper extends BaseMapper<Child> {
}