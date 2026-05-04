package com.driving.school.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.driving.school.entity.Student;
import com.driving.school.mapper.StudentMapper;
import com.driving.school.service.StudentService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
public class StudentServiceImpl extends ServiceImpl<StudentMapper, Student> implements StudentService {

    @Override
    public Page<Student> findByPage(Integer page, Integer size, String keyword, Integer currentStage, Integer status) {
        Page<Student> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Student::getStudentName, keyword)
                    .or().like(Student::getStudentCode, keyword)
                    .or().like(Student::getIdCard, keyword)
                    .or().like(Student::getPhone, keyword);
        }
        
        if (currentStage != null) {
            wrapper.eq(Student::getCurrentStage, currentStage);
        }
        
        if (status != null) {
            wrapper.eq(Student::getStatus, status);
        }
        
        wrapper.orderByDesc(Student::getCreateTime);
        return this.page(pageParam, wrapper);
    }

    @Override
    public String generateStudentCode() {
        String yearPrefix = "S" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy"));
        long count = this.count(new LambdaQueryWrapper<Student>()
                .likeRight(Student::getStudentCode, yearPrefix));
        return yearPrefix + String.format("%04d", count + 1);
    }

    @Override
    public long countByCurrentStage(Integer currentStage) {
        return this.count(new LambdaQueryWrapper<Student>()
                .eq(Student::getCurrentStage, currentStage)
                .eq(Student::getStatus, 1));
    }

    @Override
    public long countByStatus(Integer status) {
        return this.count(new LambdaQueryWrapper<Student>()
                .eq(Student::getStatus, status));
    }
}
