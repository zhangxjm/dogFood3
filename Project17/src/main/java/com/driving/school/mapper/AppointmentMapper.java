package com.driving.school.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.driving.school.entity.Appointment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface AppointmentMapper extends BaseMapper<Appointment> {
    
    @Select("SELECT a.*, st.name as student_name, c.name as coach_name, " +
            "v.plate_number as vehicle_plate, s.schedule_date, " +
            "ts.slot_name, TIME_FORMAT(ts.start_time, '%H:%i') as start_time, " +
            "TIME_FORMAT(ts.end_time, '%H:%i') as end_time " +
            "FROM appointment a " +
            "LEFT JOIN student st ON a.student_id = st.id " +
            "LEFT JOIN schedule s ON a.schedule_id = s.id " +
            "LEFT JOIN coach c ON s.coach_id = c.id " +
            "LEFT JOIN vehicle v ON s.vehicle_id = v.id " +
            "LEFT JOIN time_slot ts ON s.slot_id = ts.id " +
            "WHERE a.student_id = #{studentId} AND a.deleted = 0 " +
            "ORDER BY a.create_time DESC")
    List<Appointment> findByStudentIdWithDetails(@Param("studentId") Long studentId);
    
    @Select("SELECT a.*, st.name as student_name, c.name as coach_name, " +
            "v.plate_number as vehicle_plate, s.schedule_date, " +
            "ts.slot_name, TIME_FORMAT(ts.start_time, '%H:%i') as start_time, " +
            "TIME_FORMAT(ts.end_time, '%H:%i') as end_time " +
            "FROM appointment a " +
            "LEFT JOIN student st ON a.student_id = st.id " +
            "LEFT JOIN schedule s ON a.schedule_id = s.id " +
            "LEFT JOIN coach c ON s.coach_id = c.id " +
            "LEFT JOIN vehicle v ON s.vehicle_id = v.id " +
            "LEFT JOIN time_slot ts ON s.slot_id = ts.id " +
            "WHERE a.schedule_id = #{scheduleId} AND a.deleted = 0 " +
            "ORDER BY a.create_time DESC")
    List<Appointment> findByScheduleIdWithDetails(@Param("scheduleId") Long scheduleId);
    
    @Select("SELECT a.*, st.name as student_name, c.name as coach_name, " +
            "v.plate_number as vehicle_plate, s.schedule_date, " +
            "ts.slot_name, TIME_FORMAT(ts.start_time, '%H:%i') as start_time, " +
            "TIME_FORMAT(ts.end_time, '%H:%i') as end_time " +
            "FROM appointment a " +
            "LEFT JOIN student st ON a.student_id = st.id " +
            "LEFT JOIN schedule s ON a.schedule_id = s.id " +
            "LEFT JOIN coach c ON s.coach_id = c.id " +
            "LEFT JOIN vehicle v ON s.vehicle_id = v.id " +
            "LEFT JOIN time_slot ts ON s.slot_id = ts.id " +
            "WHERE a.student_id = #{studentId} AND a.schedule_id = #{scheduleId} " +
            "AND a.status IN (1, 2) AND a.deleted = 0")
    List<Appointment> checkExistingAppointment(@Param("studentId") Long studentId, 
                                                @Param("scheduleId") Long scheduleId);
    
    @Select("SELECT a.*, st.name as student_name, c.name as coach_name, " +
            "v.plate_number as vehicle_plate, s.schedule_date, " +
            "ts.slot_name, TIME_FORMAT(ts.start_time, '%H:%i') as start_time, " +
            "TIME_FORMAT(ts.end_time, '%H:%i') as end_time " +
            "FROM appointment a " +
            "LEFT JOIN student st ON a.student_id = st.id " +
            "LEFT JOIN schedule s ON a.schedule_id = s.id " +
            "LEFT JOIN coach c ON s.coach_id = c.id " +
            "LEFT JOIN vehicle v ON s.vehicle_id = v.id " +
            "LEFT JOIN time_slot ts ON s.slot_id = ts.id " +
            "WHERE a.deleted = 0 ORDER BY a.create_time DESC")
    List<Appointment> findAllWithDetails();
}
