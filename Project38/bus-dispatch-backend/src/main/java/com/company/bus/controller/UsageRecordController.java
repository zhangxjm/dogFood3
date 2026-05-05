package com.company.bus.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.bus.common.Result;
import com.company.bus.entity.BusUsageRecord;
import com.company.bus.mapper.BusUsageRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usage")
public class UsageRecordController {
    
    @Autowired
    private BusUsageRecordMapper usageRecordMapper;
    
    @GetMapping("/page")
    public Result<Page<BusUsageRecord>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String plateNumber,
            @RequestParam(required = false) String driverName) {
        
        Page<BusUsageRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<BusUsageRecord> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(plateNumber)) {
            wrapper.like(BusUsageRecord::getPlateNumber, plateNumber);
        }
        if (StringUtils.hasText(driverName)) {
            wrapper.like(BusUsageRecord::getDriverName, driverName);
        }
        wrapper.orderByDesc(BusUsageRecord::getCreateTime);
        
        Page<BusUsageRecord> result = usageRecordMapper.selectPage(page, wrapper);
        return Result.success(result);
    }
    
    @GetMapping("/{id}")
    public Result<BusUsageRecord> getById(@PathVariable Long id) {
        BusUsageRecord record = usageRecordMapper.selectById(id);
        return Result.success(record);
    }
    
    @PostMapping
    public Result<String> add(@RequestBody BusUsageRecord record) {
        usageRecordMapper.insert(record);
        return Result.success("新增成功");
    }
    
    @PutMapping
    public Result<String> update(@RequestBody BusUsageRecord record) {
        usageRecordMapper.updateById(record);
        return Result.success("更新成功");
    }
    
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        usageRecordMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
