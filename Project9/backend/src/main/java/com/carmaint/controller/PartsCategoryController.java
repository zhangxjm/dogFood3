package com.carmaint.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.carmaint.common.Result;
import com.carmaint.entity.PartsCategory;
import com.carmaint.service.PartsCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "配件分类管理")
@RestController
@RequestMapping("/api/partsCategory")
@RequiredArgsConstructor
public class PartsCategoryController {

    private final PartsCategoryService partsCategoryService;

    @Operation(summary = "查询所有分类")
    @GetMapping("/list")
    public Result<List<PartsCategory>> list() {
        List<PartsCategory> list = partsCategoryService.list(
                new LambdaQueryWrapper<PartsCategory>()
                        .eq(PartsCategory::getStatus, 1)
                        .orderByAsc(PartsCategory::getSortOrder)
        );
        return Result.success(list);
    }

    @Operation(summary = "根据ID查询分类")
    @GetMapping("/{id}")
    public Result<PartsCategory> getById(@PathVariable Long id) {
        PartsCategory category = partsCategoryService.getById(id);
        return Result.success(category);
    }

    @Operation(summary = "新增分类")
    @PostMapping
    public Result<Void> save(@RequestBody PartsCategory partsCategory) {
        partsCategoryService.save(partsCategory);
        return Result.success();
    }

    @Operation(summary = "更新分类")
    @PutMapping
    public Result<Void> update(@RequestBody PartsCategory partsCategory) {
        partsCategoryService.updateById(partsCategory);
        return Result.success();
    }

    @Operation(summary = "删除分类")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        partsCategoryService.removeById(id);
        return Result.success();
    }
}
