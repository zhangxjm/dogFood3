package com.driving.school.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.driving.school.entity.VehicleType;

import java.util.List;

public interface VehicleTypeService extends IService<VehicleType> {
    
    Page<VehicleType> findByPage(Integer page, Integer size, String keyword);
    
    List<VehicleType> findAllActive();
}
