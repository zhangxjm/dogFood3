package com.studyroom.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.studyroom.common.Result;
import com.studyroom.entity.TimeSlot;
import com.studyroom.mapper.TimeSlotMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TimeSlotService {

    private final TimeSlotMapper timeSlotMapper;

    public Result<List<TimeSlot>> getAllTimeSlots() {
        LambdaQueryWrapper<TimeSlot> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByAsc(TimeSlot::getStartTime);
        List<TimeSlot> slots = timeSlotMapper.selectList(queryWrapper);
        return Result.success(slots);
    }

    public Result<TimeSlot> getTimeSlotById(Long id) {
        TimeSlot slot = timeSlotMapper.selectById(id);
        if (slot == null) {
            return Result.error("时段不存在");
        }
        return Result.success(slot);
    }

    @Transactional
    public Result<TimeSlot> createTimeSlot(TimeSlot timeSlot) {
        timeSlot.setCreatedAt(LocalDateTime.now());
        timeSlot.setUpdatedAt(LocalDateTime.now());
        timeSlot.setStatus(1);
        
        timeSlotMapper.insert(timeSlot);
        return Result.success("时段创建成功", timeSlot);
    }

    @Transactional
    public Result<TimeSlot> updateTimeSlot(Long id, TimeSlot timeSlot) {
        TimeSlot existingSlot = timeSlotMapper.selectById(id);
        if (existingSlot == null) {
            return Result.error("时段不存在");
        }
        
        timeSlot.setId(id);
        timeSlot.setUpdatedAt(LocalDateTime.now());
        timeSlotMapper.updateById(timeSlot);
        
        return Result.success("时段更新成功", timeSlotMapper.selectById(id));
    }

    @Transactional
    public Result<Void> deleteTimeSlot(Long id) {
        TimeSlot slot = timeSlotMapper.selectById(id);
        if (slot == null) {
            return Result.error("时段不存在");
        }
        
        timeSlotMapper.deleteById(id);
        return Result.success();
    }

    @Transactional
    public Result<TimeSlot> updateTimeSlotStatus(Long id, Integer status) {
        TimeSlot slot = timeSlotMapper.selectById(id);
        if (slot == null) {
            return Result.error("时段不存在");
        }
        
        slot.setStatus(status);
        slot.setUpdatedAt(LocalDateTime.now());
        timeSlotMapper.updateById(slot);
        
        return Result.success("状态更新成功", slot);
    }
}
