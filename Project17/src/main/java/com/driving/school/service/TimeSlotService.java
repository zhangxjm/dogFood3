package com.driving.school.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.driving.school.entity.TimeSlot;
import com.driving.school.mapper.TimeSlotMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TimeSlotService extends ServiceImpl<TimeSlotMapper, TimeSlot> {
    
    public List<TimeSlot> listActiveSlots() {
        return list(new LambdaQueryWrapper<TimeSlot>()
                .eq(TimeSlot::getStatus, 1)
                .eq(TimeSlot::getDeleted, 0)
                .orderByAsc(TimeSlot::getDayOfWeek)
                .orderByAsc(TimeSlot::getStartTime));
    }
    
    public List<TimeSlot> listByDayOfWeek(Integer dayOfWeek) {
        return list(new LambdaQueryWrapper<TimeSlot>()
                .eq(TimeSlot::getDayOfWeek, dayOfWeek)
                .eq(TimeSlot::getStatus, 1)
                .eq(TimeSlot::getDeleted, 0)
                .orderByAsc(TimeSlot::getStartTime));
    }
    
    @Transactional(rollbackFor = Exception.class)
    public boolean addTimeSlot(TimeSlot timeSlot) {
        timeSlot.setStatus(1);
        return save(timeSlot);
    }
    
    @Transactional(rollbackFor = Exception.class)
    public boolean updateTimeSlot(TimeSlot timeSlot) {
        return updateById(timeSlot);
    }
    
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteTimeSlot(Long id) {
        return removeById(id);
    }
    
    public TimeSlot getSlotById(Long id) {
        return getById(id);
    }
}
