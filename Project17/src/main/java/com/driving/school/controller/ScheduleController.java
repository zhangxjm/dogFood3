package com.driving.school.controller;

import com.driving.school.common.Result;
import com.driving.school.entity.Schedule;
import com.driving.school.service.ScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/schedule")
public class ScheduleController {
    
    @Autowired
    private ScheduleService scheduleService;
    
    @GetMapping("/date/{date}")
    public Result<List<Schedule>> getByDate(@PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        List<Schedule> list = scheduleService.getByDate(date);
        return Result.success(list);
    }
    
    @GetMapping("/available")
    public Result<List<Schedule>> getAvailable() {
        List<Schedule> list = scheduleService.getAvailableSchedules();
        return Result.success(list);
    }
    
    @GetMapping("/{id}")
    public Result<Schedule> getById(@PathVariable Long id) {
        Schedule schedule = scheduleService.getByIdWithDetails(id);
        if (schedule == null) {
            return Result.error("排班不存在");
        }
        return Result.success(schedule);
    }
    
    @PostMapping("/add")
    public Result<Boolean> add(@RequestBody Schedule schedule) {
        try {
            boolean result = scheduleService.addSchedule(schedule);
            return result ? Result.success() : Result.error("添加失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/update")
    public Result<Boolean> update(@RequestBody Schedule schedule) {
        try {
            boolean result = scheduleService.updateSchedule(schedule);
            return result ? Result.success() : Result.error("更新失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/delete/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        try {
            boolean result = scheduleService.deleteSchedule(id);
            return result ? Result.success() : Result.error("删除失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @GetMapping("/check-conflict")
    public Result<String> checkConflict(
            @RequestParam Long coachId,
            @RequestParam Long vehicleId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date,
            @RequestParam Long slotId,
            @RequestParam(required = false) Long excludeId) {
        String conflict = scheduleService.checkConflict(coachId, vehicleId, date, slotId, excludeId);
        if (conflict != null) {
            return Result.error(conflict);
        }
        return Result.success("无冲突");
    }
}
