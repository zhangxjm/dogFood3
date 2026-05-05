package com.driving.school.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.driving.school.entity.Vehicle;
import com.driving.school.mapper.VehicleMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VehicleService extends ServiceImpl<VehicleMapper, Vehicle> {
    
    public List<Vehicle> listActiveVehicles() {
        return list(new LambdaQueryWrapper<Vehicle>()
                .eq(Vehicle::getStatus, 1)
                .eq(Vehicle::getDeleted, 0)
                .orderByDesc(Vehicle::getCreateTime));
    }
    
    public List<Vehicle> listByType(String vehicleType) {
        return list(new LambdaQueryWrapper<Vehicle>()
                .eq(Vehicle::getVehicleType, vehicleType)
                .eq(Vehicle::getStatus, 1)
                .eq(Vehicle::getDeleted, 0));
    }
    
    @Transactional(rollbackFor = Exception.class)
    public boolean addVehicle(Vehicle vehicle) {
        vehicle.setStatus(1);
        return save(vehicle);
    }
    
    @Transactional(rollbackFor = Exception.class)
    public boolean updateVehicle(Vehicle vehicle) {
        return updateById(vehicle);
    }
    
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteVehicle(Long id) {
        return removeById(id);
    }
    
    public Vehicle getVehicleById(Long id) {
        return getById(id);
    }
    
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStatus(Long id, Integer status) {
        Vehicle vehicle = new Vehicle();
        vehicle.setId(id);
        vehicle.setStatus(status);
        return updateById(vehicle);
    }
}
