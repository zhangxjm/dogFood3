package com.driving.school.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.driving.school.entity.Schedule;
import com.driving.school.mapper.ScheduleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ScheduleService extends ServiceImpl<ScheduleMapper, Schedule> {
    
    @Autowired
    private ScheduleMapper scheduleMapper;
    
    public List<Schedule> getByDate(LocalDate date) {
        return scheduleMapper.findByDateWithDetails(date);
    }
    
    public Schedule getByIdWithDetails(Long id) {
        return scheduleMapper.findByIdWithDetails(id);
    }
    
    public List<Schedule> getByDateRange(LocalDate startDate, LocalDate endDate) {
        return scheduleMapper.findByDateRangeWithDetails(startDate, endDate);
    }
    
    public String checkConflict(Long coachId, Long vehicleId, LocalDate date, Long slotId, Long excludeScheduleId) {
        List<Schedule> coachConflicts = scheduleMapper.checkCoachConflict(coachId, date, slotId);
        if (coachConflicts != null && !coachConflicts.isEmpty()) {
            for (Schedule s : coachConflicts) {
                if (excludeScheduleId == null || !s.getId().equals(excludeScheduleId)) {
                    return "该教练在这个时段已有排班";
                }
            }
        }
        
        List<Schedule> vehicleConflicts = scheduleMapper.checkVehicleConflict(vehicleId, date, slotId);
        if (vehicleConflicts != null && !vehicleConflicts.isEmpty()) {
            for (Schedule s : vehicleConflicts) {
                if (excludeScheduleId == null || !s.getId().equals(excludeScheduleId)) {
                    return "该车辆在这个时段已有排班";
                }
            }
        }
        
        return null;
    }
    
    @Transactional(rollbackFor = Exception.class)
    public boolean addSchedule(Schedule schedule) {
        String conflict = checkConflict(schedule.getCoachId(), schedule.getVehicleId(), 
                schedule.getScheduleDate(), schedule.getSlotId(), null);
        if (conflict != null) {
            throw new RuntimeException(conflict);
        }
        
        schedule.setStatus(1);
        schedule.setCurrentStudents(0);
        if (schedule.getMaxStudents() == null) {
            schedule.setMaxStudents(4);
        }
        return save(schedule);
    }
    
    @Transactional(rollbackFor = Exception.class)
    public boolean updateSchedule(Schedule schedule) {
        Schedule existing = getById(schedule.getId());
        if (existing == null) {
            throw new RuntimeException("排班不存在");
        }
        
        if (schedule.getCoachId() == null) schedule.setCoachId(existing.getCoachId());
        if (schedule.getVehicleId() == null) schedule.setVehicleId(existing.getVehicleId());
        if (schedule.getScheduleDate() == null) schedule.setScheduleDate(existing.getScheduleDate());
        if (schedule.getSlotId() == null) schedule.setSlotId(existing.getSlotId());
        
        String conflict = checkConflict(schedule.getCoachId(), schedule.getVehicleId(), 
                schedule.getScheduleDate(), schedule.getSlotId(), schedule.getId());
        if (conflict != null) {
            throw new RuntimeException(conflict);
        }
        
        return updateById(schedule);
    }
    
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteSchedule(Long id) {
        Schedule schedule = getById(id);
        if (schedule != null && schedule.getCurrentStudents() > 0) {
            throw new RuntimeException("该排班已有学员预约，无法删除");
        }
        return removeById(id);
    }
    
    @Transactional(rollbackFor = Exception.class)
    public boolean incrementStudents(Long scheduleId) {
        Schedule schedule = getById(scheduleId);
        if (schedule == null) {
            return false;
        }
        if (schedule.getCurrentStudents() >= schedule.getMaxStudents()) {
            throw new RuntimeException("该时段预约已满");
        }
        schedule.setCurrentStudents(schedule.getCurrentStudents() + 1);
        if (schedule.getCurrentStudents() >= schedule.getMaxStudents()) {
            schedule.setStatus(2);
        }
        return updateById(schedule);
    }
    
    @Transactional(rollbackFor = Exception.class)
    public boolean decrementStudents(Long scheduleId) {
        Schedule schedule = getById(scheduleId);
        if (schedule == null) {
            return false;
        }
        if (schedule.getCurrentStudents() > 0) {
            schedule.setCurrentStudents(schedule.getCurrentStudents() - 1);
            if (schedule.getCurrentStudents() < schedule.getMaxStudents() && schedule.getStatus() == 2) {
                schedule.setStatus(1);
            }
            return updateById(schedule);
        }
        return true;
    }
    
    public List<Schedule> getAvailableSchedules() {
        LocalDate today = LocalDate.now();
        LocalDate endDate = today.plusDays(14);
        List<Schedule> schedules = scheduleMapper.findByDateRangeWithDetails(today, endDate);
        return schedules.stream()
                .filter(s -> s.getStatus() == 1 && s.getCurrentStudents() < s.getMaxStudents())
                .toList();
    }
}
