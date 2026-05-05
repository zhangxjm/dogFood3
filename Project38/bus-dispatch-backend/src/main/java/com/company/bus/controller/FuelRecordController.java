package com.company.bus.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.bus.annotation.OperationLog;
import com.company.bus.common.Result;
import com.company.bus.entity.BusFuelRecord;
import com.company.bus.entity.BusVehicle;
import com.company.bus.entity.SysUser;
import com.company.bus.mapper.BusFuelRecordMapper;
import com.company.bus.mapper.BusVehicleMapper;
import com.company.bus.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/fuel")
public class FuelRecordController {
    
    @Autowired
    private BusFuelRecordMapper fuelRecordMapper;
    
    @Autowired
    private BusVehicleMapper vehicleMapper;
    
    @Autowired
    private SysUserMapper userMapper;
    
    @GetMapping("/page")
    public Result<Page<BusFuelRecord>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String plateNumber) {
        
        Page<BusFuelRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<BusFuelRecord> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(plateNumber)) {
            wrapper.like(BusFuelRecord::getPlateNumber, plateNumber);
        }
        wrapper.orderByDesc(BusFuelRecord::getCreateTime);
        
        Page<BusFuelRecord> result = fuelRecordMapper.selectPage(page, wrapper);
        return Result.success(result);
    }
    
    @GetMapping("/{id}")
    public Result<BusFuelRecord> getById(@PathVariable Long id) {
        BusFuelRecord record = fuelRecordMapper.selectById(id);
        return Result.success(record);
    }
    
    @PostMapping
    @OperationLog(module = "油耗管理", operation = "新增油耗")
    public Result<String> add(@RequestBody BusFuelRecord record) {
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
        
        if (record.getFuelAmount() != null && record.getUnitPrice() != null) {
            record.setTotalAmount(record.getFuelAmount().multiply(record.getUnitPrice()));
        }
        
        fuelRecordMapper.insert(record);
        return Result.success("登记成功");
    }
    
    @PutMapping
    @OperationLog(module = "油耗管理", operation = "编辑油耗")
    public Result<String> update(@RequestBody BusFuelRecord record) {
        if (record.getVehicleId() != null) {
            BusVehicle vehicle = vehicleMapper.selectById(record.getVehicleId());
            if (vehicle != null) {
                record.setPlateNumber(vehicle.getPlateNumber());
            }
        }
        
        if (record.getFuelAmount() != null && record.getUnitPrice() != null) {
            record.setTotalAmount(record.getFuelAmount().multiply(record.getUnitPrice()));
        }
        
        fuelRecordMapper.updateById(record);
        return Result.success("更新成功");
    }
    
    @DeleteMapping("/{id}")
    @OperationLog(module = "油耗管理", operation = "删除油耗")
    public Result<String> delete(@PathVariable Long id) {
        fuelRecordMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
