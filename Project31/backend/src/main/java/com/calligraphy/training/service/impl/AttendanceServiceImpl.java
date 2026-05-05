package com.calligraphy.training.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.calligraphy.training.entity.Attendance;
import com.calligraphy.training.entity.HourDeduction;
import com.calligraphy.training.entity.StudentCourse;
import com.calligraphy.training.mapper.AttendanceMapper;
import com.calligraphy.training.mapper.HourDeductionMapper;
import com.calligraphy.training.mapper.StudentCourseMapper;
import com.calligraphy.training.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class AttendanceServiceImpl extends ServiceImpl<AttendanceMapper, Attendance> implements AttendanceService {

    private final StudentCourseMapper studentCourseMapper;
    private final HourDeductionMapper hourDeductionMapper;

    @Override
    public Page<Attendance> pageList(Integer page, Integer size, Long studentId, Long courseId, Long teacherId, LocalDate attendanceDate) {
        LambdaQueryWrapper<Attendance> wrapper = new LambdaQueryWrapper<>();
        if (studentId != null) {
            wrapper.eq(Attendance::getStudentId, studentId);
        }
        if (courseId != null) {
            wrapper.eq(Attendance::getCourseId, courseId);
        }
        if (teacherId != null) {
            wrapper.eq(Attendance::getTeacherId, teacherId);
        }
        if (attendanceDate != null) {
            wrapper.eq(Attendance::getAttendanceDate, attendanceDate);
        }
        wrapper.orderByDesc(Attendance::getAttendanceDate, Attendance::getCreateTime);
        return this.page(new Page<>(page, size), wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean checkIn(Attendance attendance) {
        StudentCourse studentCourse = studentCourseMapper.selectById(attendance.getStudentCourseId());
        if (studentCourse == null) {
            throw new RuntimeException("学员课程关联不存在");
        }
        
        if (studentCourse.getRemainingHours() < attendance.getHours()) {
            throw new RuntimeException("学员剩余课时不足");
        }
        
        int beforeHours = studentCourse.getRemainingHours();
        int afterHours = beforeHours - attendance.getHours();
        
        studentCourse.setRemainingHours(afterHours);
        studentCourse.setUsedHours(studentCourse.getUsedHours() + attendance.getHours());
        studentCourseMapper.updateById(studentCourse);
        
        this.save(attendance);
        
        HourDeduction deduction = new HourDeduction();
        deduction.setStudentCourseId(studentCourse.getId());
        deduction.setStudentId(studentCourse.getStudentId());
        deduction.setCourseId(studentCourse.getCourseId());
        deduction.setAttendanceId(attendance.getId());
        deduction.setHours(attendance.getHours());
        deduction.setBeforeHours(beforeHours);
        deduction.setAfterHours(afterHours);
        deduction.setReason("上课打卡");
        hourDeductionMapper.insert(deduction);
        
        return true;
    }
}