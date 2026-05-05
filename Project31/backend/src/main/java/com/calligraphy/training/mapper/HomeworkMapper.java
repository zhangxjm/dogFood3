package com.calligraphy.training.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.calligraphy.training.entity.Homework;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HomeworkMapper extends BaseMapper<Homework> {
}