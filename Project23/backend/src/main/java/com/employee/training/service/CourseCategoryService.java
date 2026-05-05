package com.employee.training.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.employee.training.entity.CourseCategory;

import java.util.List;

public interface CourseCategoryService extends IService<CourseCategory> {
    
    List<CourseCategory> getCategoryTree();
}
