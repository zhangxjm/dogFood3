package com.studyroom.controller;

import com.studyroom.common.Result;
import com.studyroom.entity.TimeSlot;
import com.studyroom.service.TimeSlotService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/time-slots")
@RequiredArgsConstructor
public class TimeSlotController {

    private final TimeSlotService timeSlotService;

    @GetMapping
    public Result<List<TimeSlot>> getAllTimeSlots() {
        return timeSlotService.getAllTimeSlots();
    }

    @GetMapping("/{id}")
    public Result<TimeSlot> getTimeSlotById(@PathVariable Long id) {
        return timeSlotService.getTimeSlotById(id);
    }

    @PostMapping
    public Result<TimeSlot> createTimeSlot(@RequestBody TimeSlot timeSlot) {
        return timeSlotService.createTimeSlot(timeSlot);
    }

    @PutMapping("/{id}")
    public Result<TimeSlot> updateTimeSlot(@PathVariable Long id, @RequestBody TimeSlot timeSlot) {
        return timeSlotService.updateTimeSlot(id, timeSlot);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteTimeSlot(@PathVariable Long id) {
        return timeSlotService.deleteTimeSlot(id);
    }

    @PutMapping("/{id}/status")
    public Result<TimeSlot> updateTimeSlotStatus(
            @PathVariable Long id,
            @RequestParam Integer status) {
        return timeSlotService.updateTimeSlotStatus(id, status);
    }
}
