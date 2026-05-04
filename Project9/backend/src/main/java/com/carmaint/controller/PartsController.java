package com.carmaint.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carmaint.common.PageQuery;
import com.carmaint.common.Result;
import com.carmaint.entity.Parts;
import com.carmaint.service.PartsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "配件管理")
@RestController
@RequestMapping("/api/parts")
@RequiredArgsConstructor
public class PartsController {

    private final PartsService partsService;

    @Operation(summary = "分页查询配件")
    @GetMapping("/page")
    public Result<List<Parts>> page(PageQuery pageQuery,
                                      @RequestParam(required = false) Long categoryId,
                                      @RequestParam(required = false) String partsName,
                                      @RequestParam(required = false) String partsCode) {
        Page<Parts> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<Parts> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(categoryId != null, Parts::getCategoryId, categoryId)
                .like(StringUtils.hasText(partsName), Parts::getPartsName, partsName)
                .like(StringUtils.hasText(partsCode), Parts::getPartsCode, partsCode)
                .orderByDesc(Parts::getCreateTime);
        Page<Parts> result = partsService.page(page, wrapper);
        return Result.success(result.getRecords(), result.getTotal());
    }

    @Operation(summary = "查询所有启用配件")
    @GetMapping("/list")
    public Result<List<Parts>> list() {
        List<Parts> list = partsService.list(
                new LambdaQueryWrapper<Parts>()
                        .eq(Parts::getStatus, 1)
                        .orderByAsc(Parts::getPartsName)
        );
        return Result.success(list);
    }

    @Operation(summary = "根据ID查询配件")
    @GetMapping("/{id}")
    public Result<Parts> getById(@PathVariable Long id) {
        Parts parts = partsService.getById(id);
        return Result.success(parts);
    }

    @Operation(summary = "新增配件")
    @PostMapping
    public Result<Void> save(@RequestBody Parts parts) {
        partsService.save(parts);
        return Result.success();
    }

    @Operation(summary = "更新配件")
    @PutMapping
    public Result<Void> update(@RequestBody Parts parts) {
        partsService.updateById(parts);
        return Result.success();
    }

    @Operation(summary = "删除配件")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        partsService.removeById(id);
        return Result.success();
    }
}
