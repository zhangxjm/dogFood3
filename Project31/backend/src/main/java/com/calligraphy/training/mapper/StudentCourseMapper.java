package com.calligraphy.training.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.calligraphy.training.entity.StudentCourse;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface StudentCourseMapper extends BaseMapper<StudentCourse> {
}