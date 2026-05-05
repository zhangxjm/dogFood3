package com.driving.school.controller;

import com.driving.school.common.Result;
import com.driving.school.entity.MaintenanceRecord;
import com.driving.school.service.MaintenanceRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/maintenance")
public class MaintenanceRecordController {
    
    @Autowired
    private MaintenanceRecordService maintenanceRecordService;
    
    @GetMapping("/list")
    public Result<List<MaintenanceRecord>> list() {
        List<MaintenanceRecord> list = maintenanceRecordService.getAllRecords();
        return Result.success(list);
    }
    
    @GetMapping("/vehicle/{vehicleId}")
    public Result<List<MaintenanceRecord>> getByVehicleId(@PathVariable Long vehicleId) {
        List<MaintenanceRecord> list = maintenanceRecordService.getByVehicleId(vehicleId);
        return Result.success(list);
    }
    
    @GetMapping("/{id}")
    public Result<MaintenanceRecord> getById(@PathVariable Long id) {
        MaintenanceRecord record = maintenanceRecordService.getById(id);
        if (record == null) {
            return Result.error("维护记录不存在");
        }
        return Result.success(record);
    }
    
    @PostMapping("/add")
    public Result<Boolean> add(@RequestBody MaintenanceRecord record) {
        try {
            boolean result = maintenanceRecordService.addMaintenanceRecord(record);
            return result ? Result.success() : Result.error("添加失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/update")
    public Result<Boolean> update(@RequestBody MaintenanceRecord record) {
        try {
            boolean result = maintenanceRecordService.updateMaintenanceRecord(record);
            return result ? Result.success() : Result.error("更新失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/delete/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        try {
            boolean result = maintenanceRecordService.deleteMaintenanceRecord(id);
            return result ? Result.success() : Result.error("删除失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
