package com.carmaint.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carmaint.common.PageQuery;
import com.carmaint.common.Result;
import com.carmaint.entity.Vehicle;
import com.carmaint.service.VehicleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "车辆档案管理")
@RestController
@RequestMapping("/api/vehicle")
@RequiredArgsConstructor
public class VehicleController {

    private final VehicleService vehicleService;

    @Operation(summary = "分页查询车辆")
    @GetMapping("/page")
    public Result<List<Vehicle>> page(PageQuery pageQuery,
                                        @RequestParam(required = false) Long ownerId,
                                        @RequestParam(required = false) String plateNumber) {
        Page<Vehicle> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<Vehicle> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ownerId != null, Vehicle::getOwnerId, ownerId)
                .like(StringUtils.hasText(plateNumber), Vehicle::getPlateNumber, plateNumber)
                .orderByDesc(Vehicle::getCreateTime);
        Page<Vehicle> result = vehicleService.page(page, wrapper);
        return Result.success(result.getRecords(), result.getTotal());
    }

    @Operation(summary = "根据车牌号查询车辆")
    @GetMapping("/plate/{plateNumber}")
    public Result<Vehicle> getByPlateNumber(@PathVariable String plateNumber) {
        Vehicle vehicle = vehicleService.getOne(
                new LambdaQueryWrapper<Vehicle>().eq(Vehicle::getPlateNumber, plateNumber)
        );
        return Result.success(vehicle);
    }

    @Operation(summary = "根据ID查询车辆")
    @GetMapping("/{id}")
    public Result<Vehicle> getById(@PathVariable Long id) {
        Vehicle vehicle = vehicleService.getById(id);
        return Result.success(vehicle);
    }

    @Operation(summary = "新增车辆")
    @PostMapping
    public Result<Void> save(@RequestBody Vehicle vehicle) {
        vehicleService.save(vehicle);
        return Result.success();
    }

    @Operation(summary = "更新车辆")
    @PutMapping
    public Result<Void> update(@RequestBody Vehicle vehicle) {
        vehicleService.updateById(vehicle);
        return Result.success();
    }

    @Operation(summary = "删除车辆")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        vehicleService.removeById(id);
        return Result.success();
    }
}
