package com.carmaint.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carmaint.common.PageQuery;
import com.carmaint.common.Result;
import com.carmaint.entity.OperationLog;
import com.carmaint.service.OperationLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "操作日志管理")
@RestController
@RequestMapping("/api/operationLog")
@RequiredArgsConstructor
public class OperationLogController {

    private final OperationLogService operationLogService;

    @Operation(summary = "分页查询日志")
    @GetMapping("/page")
    public Result<List<OperationLog>> page(PageQuery pageQuery,
                                              @RequestParam(required = false) String module,
                                              @RequestParam(required = false) String operEmpName,
                                              @RequestParam(required = false) Integer status) {
        Page<OperationLog> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(module), OperationLog::getModule, module)
                .like(StringUtils.hasText(operEmpName), OperationLog::getOperEmpName, operEmpName)
                .eq(status != null, OperationLog::getStatus, status)
                .orderByDesc(OperationLog::getCreateTime);
        Page<OperationLog> result = operationLogService.page(page, wrapper);
        return Result.success(result.getRecords(), result.getTotal());
    }

    @Operation(summary = "根据ID查询日志详情")
    @GetMapping("/{id}")
    public Result<OperationLog> getById(@PathVariable Long id) {
        OperationLog log = operationLogService.getById(id);
        return Result.success(log);
    }
}
