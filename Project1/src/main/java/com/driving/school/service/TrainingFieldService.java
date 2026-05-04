package com.driving.school.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.driving.school.entity.TrainingField;

import java.util.List;

public interface TrainingFieldService extends IService<TrainingField> {
    
    Page<TrainingField> findByPage(Integer page, Integer size, String keyword);
    
    List<TrainingField> findAllActive();
}
