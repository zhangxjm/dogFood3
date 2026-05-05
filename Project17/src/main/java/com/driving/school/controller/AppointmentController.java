package com.driving.school.controller;

import com.driving.school.common.Result;
import com.driving.school.entity.Appointment;
import com.driving.school.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointment")
public class AppointmentController {
    
    @Autowired
    private AppointmentService appointmentService;
    
    @GetMapping("/list")
    public Result<List<Appointment>> list() {
        List<Appointment> list = appointmentService.getAllAppointments();
        return Result.success(list);
    }
    
    @GetMapping("/student/{studentId}")
    public Result<List<Appointment>> getByStudentId(@PathVariable Long studentId) {
        List<Appointment> list = appointmentService.getByStudentId(studentId);
        return Result.success(list);
    }
    
    @GetMapping("/schedule/{scheduleId}")
    public Result<List<Appointment>> getByScheduleId(@PathVariable Long scheduleId) {
        List<Appointment> list = appointmentService.getByScheduleId(scheduleId);
        return Result.success(list);
    }
    
    @GetMapping("/{id}")
    public Result<Appointment> getById(@PathVariable Long id) {
        Appointment appointment = appointmentService.getById(id);
        if (appointment == null) {
            return Result.error("预约不存在");
        }
        return Result.success(appointment);
    }
    
    @PostMapping("/book")
    public Result<Appointment> book(
            @RequestParam Long studentId,
            @RequestParam Long scheduleId) {
        try {
            Appointment appointment = appointmentService.createAppointment(studentId, scheduleId);
            return Result.success(appointment);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/cancel/{id}")
    public Result<Boolean> cancel(
            @PathVariable Long id,
            @RequestParam(required = false) String reason) {
        try {
            boolean result = appointmentService.cancelAppointment(id, reason);
            return result ? Result.success() : Result.error("取消失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/checkin/{id}")
    public Result<Boolean> checkIn(@PathVariable Long id) {
        try {
            boolean result = appointmentService.checkInAppointment(id);
            return result ? Result.success() : Result.error("签到失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/complete/{id}")
    public Result<Boolean> complete(@PathVariable Long id) {
        try {
            boolean result = appointmentService.completeAppointment(id);
            return result ? Result.success() : Result.error("完成失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
