package com.driving.school.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.driving.school.entity.Appointment;
import com.driving.school.entity.Schedule;
import com.driving.school.mapper.AppointmentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AppointmentService extends ServiceImpl<AppointmentMapper, Appointment> {
    
    @Autowired
    private AppointmentMapper appointmentMapper;
    
    @Autowired
    private ScheduleService scheduleService;
    
    public List<Appointment> getByStudentId(Long studentId) {
        return appointmentMapper.findByStudentIdWithDetails(studentId);
    }
    
    public List<Appointment> getByScheduleId(Long scheduleId) {
        return appointmentMapper.findByScheduleIdWithDetails(scheduleId);
    }
    
    public List<Appointment> getAllAppointments() {
        return appointmentMapper.findAllWithDetails();
    }
    
    @Transactional(rollbackFor = Exception.class)
    public Appointment createAppointment(Long studentId, Long scheduleId) {
        List<Appointment> existing = appointmentMapper.checkExistingAppointment(studentId, scheduleId);
        if (existing != null && !existing.isEmpty()) {
            throw new RuntimeException("您已预约该时段");
        }
        
        Schedule schedule = scheduleService.getById(scheduleId);
        if (schedule == null) {
            throw new RuntimeException("排班不存在");
        }
        if (schedule.getStatus() != 1) {
            throw new RuntimeException("该时段不可预约");
        }
        if (schedule.getCurrentStudents() >= schedule.getMaxStudents()) {
            throw new RuntimeException("该时段预约已满");
        }
        
        scheduleService.incrementStudents(scheduleId);
        
        Appointment appointment = new Appointment();
        appointment.setStudentId(studentId);
        appointment.setScheduleId(scheduleId);
        appointment.setAppointmentTime(LocalDateTime.now());
        appointment.setStatus(1);
        
        save(appointment);
        return appointment;
    }
    
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelAppointment(Long appointmentId, String reason) {
        Appointment appointment = getById(appointmentId);
        if (appointment == null) {
            throw new RuntimeException("预约不存在");
        }
        if (appointment.getStatus() != 1) {
            throw new RuntimeException("该预约状态不可取消");
        }
        
        scheduleService.decrementStudents(appointment.getScheduleId());
        
        appointment.setStatus(3);
        appointment.setCancelTime(LocalDateTime.now());
        appointment.setCancelReason(reason);
        return updateById(appointment);
    }
    
    @Transactional(rollbackFor = Exception.class)
    public boolean checkInAppointment(Long appointmentId) {
        Appointment appointment = getById(appointmentId);
        if (appointment == null) {
            throw new RuntimeException("预约不存在");
        }
        if (appointment.getStatus() != 1) {
            throw new RuntimeException("该预约状态不可签到");
        }
        
        appointment.setStatus(2);
        return updateById(appointment);
    }
    
    @Transactional(rollbackFor = Exception.class)
    public boolean completeAppointment(Long appointmentId) {
        Appointment appointment = getById(appointmentId);
        if (appointment == null) {
            throw new RuntimeException("预约不存在");
        }
        if (appointment.getStatus() != 2) {
            throw new RuntimeException("该预约状态不可完成");
        }
        
        appointment.setStatus(4);
        return updateById(appointment);
    }
}
