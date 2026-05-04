package com.carmaint.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carmaint.common.PageQuery;
import com.carmaint.common.Result;
import com.carmaint.entity.RepairRecord;
import com.carmaint.service.RepairRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "维修记录管理")
@RestController
@RequestMapping("/api/repairRecord")
@RequiredArgsConstructor
public class RepairRecordController {

    private final RepairRecordService repairRecordService;

    @Operation(summary = "分页查询维修记录")
    @GetMapping("/page")
    public Result<List<RepairRecord>> page(PageQuery pageQuery,
                                              @RequestParam(required = false) Long vehicleId,
                                              @RequestParam(required = false) String plateNumber,
                                              @RequestParam(required = false) String orderType) {
        Page<RepairRecord> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<RepairRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(vehicleId != null, RepairRecord::getVehicleId, vehicleId)
                .like(StringUtils.hasText(plateNumber), RepairRecord::getPlateNumber, plateNumber)
                .eq(StringUtils.hasText(orderType), RepairRecord::getOrderType, orderType)
                .orderByDesc(RepairRecord::getRepairDate);
        Page<RepairRecord> result = repairRecordService.page(page, wrapper);
        return Result.success(result.getRecords(), result.getTotal());
    }

    @Operation(summary = "根据ID查询维修记录")
    @GetMapping("/{id}")
    public Result<RepairRecord> getById(@PathVariable Long id) {
        RepairRecord record = repairRecordService.getById(id);
        return Result.success(record);
    }

    @Operation(summary = "根据车辆ID查询维修记录")
    @GetMapping("/vehicle/{vehicleId}")
    public Result<List<RepairRecord>> getByVehicleId(@PathVariable Long vehicleId) {
        List<RepairRecord> list = repairRecordService.list(
                new LambdaQueryWrapper<RepairRecord>()
                        .eq(RepairRecord::getVehicleId, vehicleId)
                        .orderByDesc(RepairRecord::getRepairDate)
        );
        return Result.success(list);
    }
}
