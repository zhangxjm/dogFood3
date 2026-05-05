package com.driving.school.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.driving.school.entity.Coach;
import com.driving.school.mapper.CoachMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CoachService extends ServiceImpl<CoachMapper, Coach> {
    
    public List<Coach> listActiveCoaches() {
        return list(new LambdaQueryWrapper<Coach>()
                .eq(Coach::getStatus, 1)
                .eq(Coach::getDeleted, 0)
                .orderByDesc(Coach::getCreateTime));
    }
    
    public List<Coach> listByTeachType(String teachType) {
        return list(new LambdaQueryWrapper<Coach>()
                .eq(Coach::getTeachType, teachType)
                .eq(Coach::getStatus, 1)
                .eq(Coach::getDeleted, 0));
    }
    
    @Transactional(rollbackFor = Exception.class)
    public boolean addCoach(Coach coach) {
        coach.setStatus(1);
        return save(coach);
    }
    
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCoach(Coach coach) {
        return updateById(coach);
    }
    
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteCoach(Long id) {
        return removeById(id);
    }
    
    public Coach getCoachById(Long id) {
        return getById(id);
    }
}
