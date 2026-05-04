package com.driving.school.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.driving.school.entity.Student;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface StudentMapper extends BaseMapper<Student> {
}
