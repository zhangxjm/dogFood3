package com.driving.school.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.driving.school.entity.VehicleType;
import com.driving.school.mapper.VehicleTypeMapper;
import com.driving.school.service.VehicleTypeService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class VehicleTypeServiceImpl extends ServiceImpl<VehicleTypeMapper, VehicleType> implements VehicleTypeService {

    @Override
    public Page<VehicleType> findByPage(Integer page, Integer size, String keyword) {
        Page<VehicleType> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<VehicleType> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.like(VehicleType::getTypeName, keyword)
                    .or().like(VehicleType::getTypeCode, keyword);
        }
        
        wrapper.orderByDesc(VehicleType::getCreateTime);
        return this.page(pageParam, wrapper);
    }

    @Override
    public List<VehicleType> findAllActive() {
        return this.list(new LambdaQueryWrapper<VehicleType>()
                .eq(VehicleType::getStatus, 1)
                .orderByAsc(VehicleType::getTypeCode));
    }
}
