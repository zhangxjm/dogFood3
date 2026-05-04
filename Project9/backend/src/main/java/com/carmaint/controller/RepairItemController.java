package com.carmaint.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carmaint.common.PageQuery;
import com.carmaint.common.Result;
import com.carmaint.entity.RepairItem;
import com.carmaint.service.RepairItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "维修项目管理")
@RestController
@RequestMapping("/api/repairItem")
@RequiredArgsConstructor
public class RepairItemController {

    private final RepairItemService repairItemService;

    @Operation(summary = "分页查询维修项目")
    @GetMapping("/page")
    public Result<List<RepairItem>> page(PageQuery pageQuery,
                                           @RequestParam(required = false) String itemName,
                                           @RequestParam(required = false) String itemType,
                                           @RequestParam(required = false) Integer status) {
        Page<RepairItem> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<RepairItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(itemName), RepairItem::getItemName, itemName)
                .eq(StringUtils.hasText(itemType), RepairItem::getItemType, itemType)
                .eq(status != null, RepairItem::getStatus, status)
                .orderByAsc(RepairItem::getSortOrder);
        Page<RepairItem> result = repairItemService.page(page, wrapper);
        return Result.success(result.getRecords(), result.getTotal());
    }

    @Operation(summary = "查询所有启用维修项目")
    @GetMapping("/list")
    public Result<List<RepairItem>> list() {
        List<RepairItem> list = repairItemService.list(
                new LambdaQueryWrapper<RepairItem>()
                        .eq(RepairItem::getStatus, 1)
                        .orderByAsc(RepairItem::getSortOrder)
        );
        return Result.success(list);
    }

    @Operation(summary = "根据ID查询维修项目")
    @GetMapping("/{id}")
    public Result<RepairItem> getById(@PathVariable Long id) {
        RepairItem item = repairItemService.getById(id);
        return Result.success(item);
    }

    @Operation(summary = "新增维修项目")
    @PostMapping
    public Result<Void> save(@RequestBody RepairItem repairItem) {
        repairItemService.save(repairItem);
        return Result.success();
    }

    @Operation(summary = "更新维修项目")
    @PutMapping
    public Result<Void> update(@RequestBody RepairItem repairItem) {
        repairItemService.updateById(repairItem);
        return Result.success();
    }

    @Operation(summary = "删除维修项目")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        repairItemService.removeById(id);
        return Result.success();
    }
}
