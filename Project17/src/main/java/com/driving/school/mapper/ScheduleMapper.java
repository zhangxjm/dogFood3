package com.driving.school.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.driving.school.entity.Schedule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface ScheduleMapper extends BaseMapper<Schedule> {
    
    @Select("SELECT s.*, c.name as coach_name, v.plate_number as vehicle_plate, " +
            "ts.slot_name, TIME_FORMAT(ts.start_time, '%H:%i') as start_time, " +
            "TIME_FORMAT(ts.end_time, '%H:%i') as end_time " +
            "FROM schedule s " +
            "LEFT JOIN coach c ON s.coach_id = c.id " +
            "LEFT JOIN vehicle v ON s.vehicle_id = v.id " +
            "LEFT JOIN time_slot ts ON s.slot_id = ts.id " +
            "WHERE s.schedule_date = #{date} AND s.deleted = 0")
    List<Schedule> findByDateWithDetails(@Param("date") LocalDate date);
    
    @Select("SELECT s.*, c.name as coach_name, v.plate_number as vehicle_plate, " +
            "ts.slot_name, TIME_FORMAT(ts.start_time, '%H:%i') as start_time, " +
            "TIME_FORMAT(ts.end_time, '%H:%i') as end_time " +
            "FROM schedule s " +
            "LEFT JOIN coach c ON s.coach_id = c.id " +
            "LEFT JOIN vehicle v ON s.vehicle_id = v.id " +
            "LEFT JOIN time_slot ts ON s.slot_id = ts.id " +
            "WHERE s.id = #{id} AND s.deleted = 0")
    Schedule findByIdWithDetails(@Param("id") Long id);
    
    @Select("SELECT s.*, c.name as coach_name, v.plate_number as vehicle_plate, " +
            "ts.slot_name, TIME_FORMAT(ts.start_time, '%H:%i') as start_time, " +
            "TIME_FORMAT(ts.end_time, '%H:%i') as end_time " +
            "FROM schedule s " +
            "LEFT JOIN coach c ON s.coach_id = c.id " +
            "LEFT JOIN vehicle v ON s.vehicle_id = v.id " +
            "LEFT JOIN time_slot ts ON s.slot_id = ts.id " +
            "WHERE s.coach_id = #{coachId} AND s.schedule_date = #{date} " +
            "AND s.slot_id = #{slotId} AND s.deleted = 0")
    List<Schedule> checkCoachConflict(@Param("coachId") Long coachId, 
                                      @Param("date") LocalDate date, 
                                      @Param("slotId") Long slotId);
    
    @Select("SELECT s.*, c.name as coach_name, v.plate_number as vehicle_plate, " +
            "ts.slot_name, TIME_FORMAT(ts.start_time, '%H:%i') as start_time, " +
            "TIME_FORMAT(ts.end_time, '%H:%i') as end_time " +
            "FROM schedule s " +
            "LEFT JOIN coach c ON s.coach_id = c.id " +
            "LEFT JOIN vehicle v ON s.vehicle_id = v.id " +
            "LEFT JOIN time_slot ts ON s.slot_id = ts.id " +
            "WHERE s.vehicle_id = #{vehicleId} AND s.schedule_date = #{date} " +
            "AND s.slot_id = #{slotId} AND s.deleted = 0")
    List<Schedule> checkVehicleConflict(@Param("vehicleId") Long vehicleId, 
                                        @Param("date") LocalDate date, 
                                        @Param("slotId") Long slotId);
    
    @Select("SELECT s.*, c.name as coach_name, v.plate_number as vehicle_plate, " +
            "ts.slot_name, TIME_FORMAT(ts.start_time, '%H:%i') as start_time, " +
            "TIME_FORMAT(ts.end_time, '%H:%i') as end_time " +
            "FROM schedule s " +
            "LEFT JOIN coach c ON s.coach_id = c.id " +
            "LEFT JOIN vehicle v ON s.vehicle_id = v.id " +
            "LEFT JOIN time_slot ts ON s.slot_id = ts.id " +
            "WHERE s.schedule_date >= #{startDate} AND s.schedule_date <= #{endDate} " +
            "AND s.deleted = 0")
    List<Schedule> findByDateRangeWithDetails(@Param("startDate") LocalDate startDate, 
                                               @Param("endDate") LocalDate endDate);
}
