package com.company.bus.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.bus.common.Result;
import com.company.bus.entity.SysOperationLog;
import com.company.bus.mapper.SysOperationLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/log")
public class OperationLogController {
    
    @Autowired
    private SysOperationLogMapper operationLogMapper;
    
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('system:log')")
    public Result<Page<SysOperationLog>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) Integer status) {
        
        Page<SysOperationLog> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysOperationLog> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(username)) {
            wrapper.like(SysOperationLog::getUsername, username);
        }
        if (StringUtils.hasText(module)) {
            wrapper.like(SysOperationLog::getModule, module);
        }
        if (status != null) {
            wrapper.eq(SysOperationLog::getStatus, status);
        }
        wrapper.orderByDesc(SysOperationLog::getCreateTime);
        
        Page<SysOperationLog> result = operationLogMapper.selectPage(page, wrapper);
        return Result.success(result);
    }
    
    @GetMapping("/{id}")
    public Result<SysOperationLog> getById(@PathVariable Long id) {
        SysOperationLog log = operationLogMapper.selectById(id);
        return Result.success(log);
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:log')")
    public Result<String> delete(@PathVariable Long id) {
        operationLogMapper.deleteById(id);
        return Result.success("删除成功");
    }
    
    @DeleteMapping("/clear")
    @PreAuthorize("hasAuthority('system:log')")
    public Result<String> clear() {
        operationLogMapper.delete(new LambdaQueryWrapper<>());
        return Result.success("清空成功");
    }
}
