package com.carmaint.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carmaint.common.PageQuery;
import com.carmaint.common.Result;
import com.carmaint.entity.CarOwner;
import com.carmaint.service.CarOwnerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "车主管理")
@RestController
@RequestMapping("/api/owner")
@RequiredArgsConstructor
public class CarOwnerController {

    private final CarOwnerService carOwnerService;

    @Operation(summary = "分页查询车主")
    @GetMapping("/page")
    public Result<List<CarOwner>> page(PageQuery pageQuery,
                                         @RequestParam(required = false) String ownerName,
                                         @RequestParam(required = false) String phone) {
        Page<CarOwner> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<CarOwner> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(ownerName), CarOwner::getOwnerName, ownerName)
                .like(StringUtils.hasText(phone), CarOwner::getPhone, phone)
                .orderByDesc(CarOwner::getCreateTime);
        Page<CarOwner> result = carOwnerService.page(page, wrapper);
        return Result.success(result.getRecords(), result.getTotal());
    }

    @Operation(summary = "查询所有车主")
    @GetMapping("/list")
    public Result<List<CarOwner>> list() {
        List<CarOwner> list = carOwnerService.list(
                new LambdaQueryWrapper<CarOwner>().orderByDesc(CarOwner::getCreateTime)
        );
        return Result.success(list);
    }

    @Operation(summary = "根据ID查询车主")
    @GetMapping("/{id}")
    public Result<CarOwner> getById(@PathVariable Long id) {
        CarOwner owner = carOwnerService.getById(id);
        return Result.success(owner);
    }

    @Operation(summary = "新增车主")
    @PostMapping
    public Result<Void> save(@RequestBody CarOwner carOwner) {
        carOwnerService.save(carOwner);
        return Result.success();
    }

    @Operation(summary = "更新车主")
    @PutMapping
    public Result<Void> update(@RequestBody CarOwner carOwner) {
        carOwnerService.updateById(carOwner);
        return Result.success();
    }

    @Operation(summary = "删除车主")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        carOwnerService.removeById(id);
        return Result.success();
    }
}
