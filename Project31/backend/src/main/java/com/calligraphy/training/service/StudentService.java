package com.calligraphy.training.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.calligraphy.training.entity.Student;

public interface StudentService extends IService<Student> {

    Page<Student> pageList(Integer page, Integer size, String name, Integer status);
}