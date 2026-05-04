package com.driving.school.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.driving.school.entity.TrainingField;
import com.driving.school.mapper.TrainingFieldMapper;
import com.driving.school.service.TrainingFieldService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class TrainingFieldServiceImpl extends ServiceImpl<TrainingFieldMapper, TrainingField> implements TrainingFieldService {

    @Override
    public Page<TrainingField> findByPage(Integer page, Integer size, String keyword) {
        Page<TrainingField> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<TrainingField> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.like(TrainingField::getFieldName, keyword)
                    .or().like(TrainingField::getFieldCode, keyword);
        }
        
        wrapper.orderByDesc(TrainingField::getCreateTime);
        return this.page(pageParam, wrapper);
    }

    @Override
    public List<TrainingField> findAllActive() {
        return this.list(new LambdaQueryWrapper<TrainingField>()
                .eq(TrainingField::getStatus, 1)
                .orderByAsc(TrainingField::getFieldCode));
    }
}
