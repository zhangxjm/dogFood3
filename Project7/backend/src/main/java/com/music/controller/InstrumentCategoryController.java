package com.music.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.common.Result;
import com.music.entity.InstrumentCategory;
import com.music.service.InstrumentCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/category")
public class InstrumentCategoryController {

    @Autowired
    private InstrumentCategoryService categoryService;

    @GetMapping("/list")
    public Result<List<InstrumentCategory>> list() {
        LambdaQueryWrapper<InstrumentCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(InstrumentCategory::getSortOrder);
        List<InstrumentCategory> list = categoryService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<Page<InstrumentCategory>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String name) {
        Page<InstrumentCategory> page = new Page<>(current, size);
        LambdaQueryWrapper<InstrumentCategory> wrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.isEmpty()) {
            wrapper.like(InstrumentCategory::getName, name);
        }
        wrapper.orderByAsc(InstrumentCategory::getSortOrder);
        Page<InstrumentCategory> result = categoryService.page(page, wrapper);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<InstrumentCategory> getById(@PathVariable Long id) {
        InstrumentCategory category = categoryService.getById(id);
        return Result.success(category);
    }

    @PostMapping
    public Result<Boolean> add(@RequestBody InstrumentCategory category) {
        boolean save = categoryService.save(category);
        return save ? Result.success(true) : Result.error("添加失败");
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody InstrumentCategory category) {
        boolean update = categoryService.updateById(category);
        return update ? Result.success(true) : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean remove = categoryService.removeById(id);
        return remove ? Result.success(true) : Result.error("删除失败");
    }
}
