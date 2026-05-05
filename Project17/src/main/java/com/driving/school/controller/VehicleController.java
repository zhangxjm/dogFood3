package com.driving.school.controller;

import com.driving.school.common.Result;
import com.driving.school.entity.Vehicle;
import com.driving.school.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehicle")
public class VehicleController {
    
    @Autowired
    private VehicleService vehicleService;
    
    @GetMapping("/list")
    public Result<List<Vehicle>> list() {
        List<Vehicle> list = vehicleService.listActiveVehicles();
        return Result.success(list);
    }
    
    @GetMapping("/all")
    public Result<List<Vehicle>> listAll() {
        List<Vehicle> list = vehicleService.list();
        return Result.success(list);
    }
    
    @GetMapping("/{id}")
    public Result<Vehicle> getById(@PathVariable Long id) {
        Vehicle vehicle = vehicleService.getVehicleById(id);
        if (vehicle == null) {
            return Result.error("车辆不存在");
        }
        return Result.success(vehicle);
    }
    
    @PostMapping("/add")
    public Result<Boolean> add(@RequestBody Vehicle vehicle) {
        try {
            boolean result = vehicleService.addVehicle(vehicle);
            return result ? Result.success() : Result.error("添加失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/update")
    public Result<Boolean> update(@RequestBody Vehicle vehicle) {
        try {
            boolean result = vehicleService.updateVehicle(vehicle);
            return result ? Result.success() : Result.error("更新失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/delete/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        try {
            boolean result = vehicleService.deleteVehicle(id);
            return result ? Result.success() : Result.error("删除失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/status/{id}")
    public Result<Boolean> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        try {
            boolean result = vehicleService.updateStatus(id, status);
            return result ? Result.success() : Result.error("更新状态失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
