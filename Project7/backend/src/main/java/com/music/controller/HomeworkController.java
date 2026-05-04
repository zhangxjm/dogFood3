package com.music.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.common.Result;
import com.music.entity.Homework;
import com.music.service.HomeworkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/homework")
public class HomeworkController {

    @Autowired
    private HomeworkService homeworkService;

    @GetMapping("/list")
    public Result<List<Homework>> list(@RequestParam(required = false) Long classId) {
        LambdaQueryWrapper<Homework> wrapper = new LambdaQueryWrapper<>();
        if (classId != null) {
            wrapper.eq(Homework::getClassId, classId);
        }
        wrapper.orderByDesc(Homework::getCreateTime);
        List<Homework> list = homeworkService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<Page<Homework>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long classId) {
        Page<Homework> page = new Page<>(current, size);
        LambdaQueryWrapper<Homework> wrapper = new LambdaQueryWrapper<>();
        if (classId != null) {
            wrapper.eq(Homework::getClassId, classId);
        }
        wrapper.orderByDesc(Homework::getCreateTime);
        Page<Homework> result = homeworkService.page(page, wrapper);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Homework> getById(@PathVariable Long id) {
        Homework homework = homeworkService.getById(id);
        return Result.success(homework);
    }

    @PostMapping
    public Result<Boolean> add(@RequestBody Homework homework) {
        boolean save = homeworkService.save(homework);
        return save ? Result.success(true) : Result.error("添加失败");
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody Homework homework) {
        boolean update = homeworkService.updateById(homework);
        return update ? Result.success(true) : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean remove = homeworkService.removeById(id);
        return remove ? Result.success(true) : Result.error("删除失败");
    }
}
