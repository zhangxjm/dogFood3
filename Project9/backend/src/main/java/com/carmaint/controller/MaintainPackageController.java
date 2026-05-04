package com.carmaint.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carmaint.common.PageQuery;
import com.carmaint.common.Result;
import com.carmaint.entity.MaintainPackage;
import com.carmaint.service.MaintainPackageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "保养套餐管理")
@RestController
@RequestMapping("/api/maintainPackage")
@RequiredArgsConstructor
public class MaintainPackageController {

    private final MaintainPackageService maintainPackageService;

    @Operation(summary = "分页查询保养套餐")
    @GetMapping("/page")
    public Result<List<MaintainPackage>> page(PageQuery pageQuery,
                                                 @RequestParam(required = false) String packageName,
                                                 @RequestParam(required = false) String packageType) {
        Page<MaintainPackage> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<MaintainPackage> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(packageName), MaintainPackage::getPackageName, packageName)
                .eq(StringUtils.hasText(packageType), MaintainPackage::getPackageType, packageType)
                .eq(MaintainPackage::getStatus, 1)
                .orderByAsc(MaintainPackage::getSortOrder);
        Page<MaintainPackage> result = maintainPackageService.page(page, wrapper);
        return Result.success(result.getRecords(), result.getTotal());
    }

    @Operation(summary = "查询所有启用套餐")
    @GetMapping("/list")
    public Result<List<MaintainPackage>> list() {
        List<MaintainPackage> list = maintainPackageService.list(
                new LambdaQueryWrapper<MaintainPackage>()
                        .eq(MaintainPackage::getStatus, 1)
                        .orderByAsc(MaintainPackage::getSortOrder)
        );
        return Result.success(list);
    }

    @Operation(summary = "根据ID查询套餐")
    @GetMapping("/{id}")
    public Result<MaintainPackage> getById(@PathVariable Long id) {
        MaintainPackage pkg = maintainPackageService.getById(id);
        return Result.success(pkg);
    }

    @Operation(summary = "新增套餐")
    @PostMapping
    public Result<Void> save(@RequestBody MaintainPackage maintainPackage) {
        maintainPackageService.save(maintainPackage);
        return Result.success();
    }

    @Operation(summary = "更新套餐")
    @PutMapping
    public Result<Void> update(@RequestBody MaintainPackage maintainPackage) {
        maintainPackageService.updateById(maintainPackage);
        return Result.success();
    }

    @Operation(summary = "删除套餐")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        maintainPackageService.removeById(id);
        return Result.success();
    }
}
