package com.driving.school.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.driving.school.entity.Coach;

import java.util.List;

public interface CoachService extends IService<Coach> {
    
    Page<Coach> findByPage(Integer page, Integer size, String keyword);
    
    List<Coach> findAllActive();
}
