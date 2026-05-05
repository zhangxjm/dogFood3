package com.company.bus.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.bus.annotation.OperationLog;
import com.company.bus.common.Result;
import com.company.bus.entity.BusVehicle;
import com.company.bus.mapper.BusVehicleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehicle")
public class VehicleController {
    
    @Autowired
    private BusVehicleMapper vehicleMapper;
    
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('vehicle:list')")
    public Result<Page<BusVehicle>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String plateNumber,
            @RequestParam(required = false) String vehicleType,
            @RequestParam(required = false) Integer status) {
        
        Page<BusVehicle> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<BusVehicle> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(plateNumber)) {
            wrapper.like(BusVehicle::getPlateNumber, plateNumber);
        }
        if (StringUtils.hasText(vehicleType)) {
            wrapper.eq(BusVehicle::getVehicleType, vehicleType);
        }
        if (status != null) {
            wrapper.eq(BusVehicle::getStatus, status);
        }
        wrapper.orderByDesc(BusVehicle::getCreateTime);
        
        Page<BusVehicle> result = vehicleMapper.selectPage(page, wrapper);
        return Result.success(result);
    }
    
    @GetMapping("/list")
    public Result<List<BusVehicle>> list(
            @RequestParam(required = false) Integer status) {
        
        LambdaQueryWrapper<BusVehicle> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(BusVehicle::getStatus, status);
        }
        wrapper.orderByAsc(BusVehicle::getPlateNumber);
        
        List<BusVehicle> list = vehicleMapper.selectList(wrapper);
        return Result.success(list);
    }
    
    @GetMapping("/{id}")
    public Result<BusVehicle> getById(@PathVariable Long id) {
        BusVehicle vehicle = vehicleMapper.selectById(id);
        return Result.success(vehicle);
    }
    
    @PostMapping
    @OperationLog(module = "车辆管理", operation = "新增车辆")
    @PreAuthorize("hasAuthority('vehicle:add')")
    public Result<String> add(@RequestBody BusVehicle vehicle) {
        BusVehicle existing = vehicleMapper.selectOne(
            new LambdaQueryWrapper<BusVehicle>()
                .eq(BusVehicle::getPlateNumber, vehicle.getPlateNumber())
        );
        if (existing != null) {
            return Result.error("车牌号已存在");
        }
        
        if (vehicle.getStatus() == null) {
            vehicle.setStatus(1);
        }
        vehicleMapper.insert(vehicle);
        return Result.success("新增成功");
    }
    
    @PutMapping
    @OperationLog(module = "车辆管理", operation = "编辑车辆")
    @PreAuthorize("hasAuthority('vehicle:edit')")
    public Result<String> update(@RequestBody BusVehicle vehicle) {
        BusVehicle existing = vehicleMapper.selectOne(
            new LambdaQueryWrapper<BusVehicle>()
                .eq(BusVehicle::getPlateNumber, vehicle.getPlateNumber())
                .ne(BusVehicle::getId, vehicle.getId())
        );
        if (existing != null) {
            return Result.error("车牌号已存在");
        }
        
        vehicleMapper.updateById(vehicle);
        return Result.success("更新成功");
    }
    
    @DeleteMapping("/{id}")
    @OperationLog(module = "车辆管理", operation = "删除车辆")
    @PreAuthorize("hasAuthority('vehicle:delete')")
    public Result<String> delete(@PathVariable Long id) {
        vehicleMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
