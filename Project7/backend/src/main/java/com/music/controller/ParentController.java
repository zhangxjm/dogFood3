package com.music.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.common.Result;
import com.music.entity.Parent;
import com.music.service.ParentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/parent")
public class ParentController {

    @Autowired
    private ParentService parentService;

    @GetMapping("/list")
    public Result<List<Parent>> list() {
        LambdaQueryWrapper<Parent> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Parent::getCreateTime);
        List<Parent> list = parentService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<Page<Parent>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String phone) {
        Page<Parent> page = new Page<>(current, size);
        LambdaQueryWrapper<Parent> wrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.isEmpty()) {
            wrapper.like(Parent::getName, name);
        }
        if (phone != null && !phone.isEmpty()) {
            wrapper.like(Parent::getPhone, phone);
        }
        wrapper.orderByDesc(Parent::getCreateTime);
        Page<Parent> result = parentService.page(page, wrapper);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Parent> getById(@PathVariable Long id) {
        Parent parent = parentService.getById(id);
        return Result.success(parent);
    }

    @PostMapping
    public Result<Boolean> add(@RequestBody Parent parent) {
        boolean save = parentService.save(parent);
        return save ? Result.success(true) : Result.error("添加失败");
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody Parent parent) {
        boolean update = parentService.updateById(parent);
        return update ? Result.success(true) : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean remove = parentService.removeById(id);
        return remove ? Result.success(true) : Result.error("删除失败");
    }
}
