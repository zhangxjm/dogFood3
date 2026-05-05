package com.company.bus.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.bus.annotation.OperationLog;
import com.company.bus.common.Result;
import com.company.bus.entity.BusMaintenanceRecord;
import com.company.bus.entity.BusVehicle;
import com.company.bus.entity.SysUser;
import com.company.bus.mapper.BusMaintenanceRecordMapper;
import com.company.bus.mapper.BusVehicleMapper;
import com.company.bus.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/maintenance")
public class MaintenanceRecordController {
    
    @Autowired
    private BusMaintenanceRecordMapper maintenanceRecordMapper;
    
    @Autowired
    private BusVehicleMapper vehicleMapper;
    
    @Autowired
    private SysUserMapper userMapper;
    
    @GetMapping("/page")
    public Result<Page<BusMaintenanceRecord>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String plateNumber,
            @RequestParam(required = false) Integer maintenanceType) {
        
        Page<BusMaintenanceRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<BusMaintenanceRecord> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(plateNumber)) {
            wrapper.like(BusMaintenanceRecord::getPlateNumber, plateNumber);
        }
        if (maintenanceType != null) {
            wrapper.eq(BusMaintenanceRecord::getMaintenanceType, maintenanceType);
        }
        wrapper.orderByDesc(BusMaintenanceRecord::getCreateTime);
        
        Page<BusMaintenanceRecord> result = maintenanceRecordMapper.selectPage(page, wrapper);
        return Result.success(result);
    }
    
    @GetMapping("/{id}")
    public Result<BusMaintenanceRecord> getById(@PathVariable Long id) {
        BusMaintenanceRecord record = maintenanceRecordMapper.selectById(id);
        return Result.success(record);
    }
    
    @PostMapping
    @OperationLog(module = "维保管理", operation = "新增维保")
    public Result<String> add(@RequestBody BusMaintenanceRecord record) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        SysUser user = userMapper.selectOne(
            new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)
        );
        
        record.setOperatorId(user.getId());
        record.setOperatorName(user.getRealName());
        
        if (record.getVehicleId() != null) {
            BusVehicle vehicle = vehicleMapper.selectById(record.getVehicleId());
            if (vehicle != null) {
                record.setPlateNumber(vehicle.getPlateNumber());
            }
        }
        
        maintenanceRecordMapper.insert(record);
        return Result.success("新增成功");
    }
    
    @PutMapping
    @OperationLog(module = "维保管理", operation = "编辑维保")
    public Result<String> update(@RequestBody BusMaintenanceRecord record) {
        if (record.getVehicleId() != null) {
            BusVehicle vehicle = vehicleMapper.selectById(record.getVehicleId());
            if (vehicle != null) {
                record.setPlateNumber(vehicle.getPlateNumber());
            }
        }
        
        maintenanceRecordMapper.updateById(record);
        return Result.success("更新成功");
    }
    
    @DeleteMapping("/{id}")
    @OperationLog(module = "维保管理", operation = "删除维保")
    public Result<String> delete(@PathVariable Long id) {
        maintenanceRecordMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
