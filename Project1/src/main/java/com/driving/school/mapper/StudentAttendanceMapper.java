package com.driving.school.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.driving.school.entity.StudentAttendance;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface StudentAttendanceMapper extends BaseMapper<StudentAttendance> {
}
