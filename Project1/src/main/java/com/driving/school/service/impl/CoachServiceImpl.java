package com.driving.school.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.driving.school.entity.Coach;
import com.driving.school.mapper.CoachMapper;
import com.driving.school.service.CoachService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class CoachServiceImpl extends ServiceImpl<CoachMapper, Coach> implements CoachService {

    @Override
    public Page<Coach> findByPage(Integer page, Integer size, String keyword) {
        Page<Coach> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Coach> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Coach::getCoachName, keyword)
                    .or().like(Coach::getCoachCode, keyword)
                    .or().like(Coach::getPhone, keyword);
        }
        
        wrapper.orderByDesc(Coach::getCreateTime);
        return this.page(pageParam, wrapper);
    }

    @Override
    public List<Coach> findAllActive() {
        return this.list(new LambdaQueryWrapper<Coach>()
                .eq(Coach::getStatus, 1)
                .orderByAsc(Coach::getCoachCode));
    }
}
