package com.calligraphy.training.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.calligraphy.training.entity.Student;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface StudentMapper extends BaseMapper<Student> {
}