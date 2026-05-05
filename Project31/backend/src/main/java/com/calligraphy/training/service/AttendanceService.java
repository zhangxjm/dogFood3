package com.calligraphy.training.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.calligraphy.training.entity.Attendance;

import java.time.LocalDate;

public interface AttendanceService extends IService<Attendance> {

    Page<Attendance> pageList(Integer page, Integer size, Long studentId, Long courseId, Long teacherId, LocalDate attendanceDate);

    boolean checkIn(Attendance attendance);
}