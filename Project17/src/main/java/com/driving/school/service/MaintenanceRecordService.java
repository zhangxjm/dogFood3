package com.driving.school.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.driving.school.entity.MaintenanceRecord;
import com.driving.school.entity.Vehicle;
import com.driving.school.mapper.MaintenanceRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MaintenanceRecordService extends ServiceImpl<MaintenanceRecordMapper, MaintenanceRecord> {
    
    @Autowired
    private MaintenanceRecordMapper maintenanceRecordMapper;
    
    @Autowired
    private VehicleService vehicleService;
    
    public List<MaintenanceRecord> getByVehicleId(Long vehicleId) {
        return maintenanceRecordMapper.findByVehicleIdWithDetails(vehicleId);
    }
    
    public List<MaintenanceRecord> getAllRecords() {
        return maintenanceRecordMapper.findAllWithDetails();
    }
    
    @Transactional(rollbackFor = Exception.class)
    public boolean addMaintenanceRecord(MaintenanceRecord record) {
        boolean result = save(record);
        
        if (result && record.getMaintenanceDate() != null) {
            Vehicle vehicle = vehicleService.getVehicleById(record.getVehicleId());
            if (vehicle != null) {
                vehicle.setLastMaintenanceDate(record.getMaintenanceDate());
                if (record.getNextMaintenanceDate() != null) {
                    vehicle.setNextMaintenanceDate(record.getNextMaintenanceDate());
                }
                vehicleService.updateVehicle(vehicle);
            }
        }
        
        return result;
    }
    
    @Transactional(rollbackFor = Exception.class)
    public boolean updateMaintenanceRecord(MaintenanceRecord record) {
        return updateById(record);
    }
    
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteMaintenanceRecord(Long id) {
        return removeById(id);
    }
}
