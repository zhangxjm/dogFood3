package com.driving.school.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.driving.school.entity.Student;

public interface StudentService extends IService<Student> {
    
    Page<Student> findByPage(Integer page, Integer size, String keyword, Integer currentStage, Integer status);
    
    String generateStudentCode();
    
    long countByCurrentStage(Integer currentStage);
    
    long countByStatus(Integer status);
}
