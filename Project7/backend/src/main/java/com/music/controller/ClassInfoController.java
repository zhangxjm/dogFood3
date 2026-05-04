package com.music.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.common.Result;
import com.music.entity.ClassInfo;
import com.music.service.ClassInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/class")
public class ClassInfoController {

    @Autowired
    private ClassInfoService classInfoService;

    @GetMapping("/list")
    public Result<List<ClassInfo>> list(@RequestParam(required = false) Long teacherId) {
        LambdaQueryWrapper<ClassInfo> wrapper = new LambdaQueryWrapper<>();
        if (teacherId != null) {
            wrapper.eq(ClassInfo::getTeacherId, teacherId);
        }
        wrapper.orderByDesc(ClassInfo::getCreateTime);
        List<ClassInfo> list = classInfoService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<Page<ClassInfo>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long teacherId) {
        Page<ClassInfo> page = new Page<>(current, size);
        LambdaQueryWrapper<ClassInfo> wrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.isEmpty()) {
            wrapper.like(ClassInfo::getName, name);
        }
        if (teacherId != null) {
            wrapper.eq(ClassInfo::getTeacherId, teacherId);
        }
        wrapper.orderByDesc(ClassInfo::getCreateTime);
        Page<ClassInfo> result = classInfoService.page(page, wrapper);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<ClassInfo> getById(@PathVariable Long id) {
        ClassInfo classInfo = classInfoService.getById(id);
        return Result.success(classInfo);
    }

    @PostMapping
    public Result<Boolean> add(@RequestBody ClassInfo classInfo) {
        boolean save = classInfoService.save(classInfo);
        return save ? Result.success(true) : Result.error("添加失败");
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody ClassInfo classInfo) {
        boolean update = classInfoService.updateById(classInfo);
        return update ? Result.success(true) : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean remove = classInfoService.removeById(id);
        return remove ? Result.success(true) : Result.error("删除失败");
    }
}
