package com.calligraphy.training.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.calligraphy.training.entity.Teacher;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TeacherMapper extends BaseMapper<Teacher> {
}