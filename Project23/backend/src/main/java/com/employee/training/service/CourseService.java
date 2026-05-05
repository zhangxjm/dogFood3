package com.employee.training.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.employee.training.entity.Course;

public interface CourseService extends IService<Course> {
    
    Page<Course> pageWithCategory(Page<Course> page, String courseName, Long categoryId);
    
    Course getDetail(Long id);
    
    void incrementViewCount(Long id);
}
