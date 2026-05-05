package com.driving.school.controller;

import com.driving.school.common.Result;
import com.driving.school.entity.TimeSlot;
import com.driving.school.service.TimeSlotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/timeslot")
public class TimeSlotController {
    
    @Autowired
    private TimeSlotService timeSlotService;
    
    @GetMapping("/list")
    public Result<List<TimeSlot>> list() {
        List<TimeSlot> list = timeSlotService.listActiveSlots();
        return Result.success(list);
    }
    
    @GetMapping("/day/{dayOfWeek}")
    public Result<List<TimeSlot>> listByDay(@PathVariable Integer dayOfWeek) {
        List<TimeSlot> list = timeSlotService.listByDayOfWeek(dayOfWeek);
        return Result.success(list);
    }
    
    @GetMapping("/{id}")
    public Result<TimeSlot> getById(@PathVariable Long id) {
        TimeSlot slot = timeSlotService.getSlotById(id);
        if (slot == null) {
            return Result.error("时段不存在");
        }
        return Result.success(slot);
    }
    
    @PostMapping("/add")
    public Result<Boolean> add(@RequestBody TimeSlot timeSlot) {
        try {
            boolean result = timeSlotService.addTimeSlot(timeSlot);
            return result ? Result.success() : Result.error("添加失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/update")
    public Result<Boolean> update(@RequestBody TimeSlot timeSlot) {
        try {
            boolean result = timeSlotService.updateTimeSlot(timeSlot);
            return result ? Result.success() : Result.error("更新失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/delete/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        try {
            boolean result = timeSlotService.deleteTimeSlot(id);
            return result ? Result.success() : Result.error("删除失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
