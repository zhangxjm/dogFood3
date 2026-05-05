package com.driving.school.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.driving.school.entity.MaintenanceRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface MaintenanceRecordMapper extends BaseMapper<MaintenanceRecord> {
    
    @Select("SELECT m.*, v.plate_number " +
            "FROM maintenance_record m " +
            "LEFT JOIN vehicle v ON m.vehicle_id = v.id " +
            "WHERE m.vehicle_id = #{vehicleId} AND m.deleted = 0 " +
            "ORDER BY m.maintenance_date DESC")
    List<MaintenanceRecord> findByVehicleIdWithDetails(@Param("vehicleId") Long vehicleId);
    
    @Select("SELECT m.*, v.plate_number " +
            "FROM maintenance_record m " +
            "LEFT JOIN vehicle v ON m.vehicle_id = v.id " +
            "WHERE m.deleted = 0 ORDER BY m.maintenance_date DESC")
    List<MaintenanceRecord> findAllWithDetails();
}
