package com.calligraphy.training.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.calligraphy.training.entity.Course;

public interface CourseService extends IService<Course> {

    Page<Course> pageList(Integer page, Integer size, String name, Integer courseType, Integer status);
}