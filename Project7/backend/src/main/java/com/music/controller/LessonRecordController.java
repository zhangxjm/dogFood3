package com.music.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.common.Result;
import com.music.entity.LessonRecord;
import com.music.service.LessonRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lesson")
public class LessonRecordController {

    @Autowired
    private LessonRecordService lessonRecordService;

    @GetMapping("/list")
    public Result<List<LessonRecord>> list(@RequestParam(required = false) Long studentId) {
        LambdaQueryWrapper<LessonRecord> wrapper = new LambdaQueryWrapper<>();
        if (studentId != null) {
            wrapper.eq(LessonRecord::getStudentId, studentId);
        }
        wrapper.orderByDesc(LessonRecord::getLessonDate);
        List<LessonRecord> list = lessonRecordService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<Page<LessonRecord>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long studentId) {
        Page<LessonRecord> page = new Page<>(current, size);
        LambdaQueryWrapper<LessonRecord> wrapper = new LambdaQueryWrapper<>();
        if (studentId != null) {
            wrapper.eq(LessonRecord::getStudentId, studentId);
        }
        wrapper.orderByDesc(LessonRecord::getCreateTime);
        Page<LessonRecord> result = lessonRecordService.page(page, wrapper);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<LessonRecord> getById(@PathVariable Long id) {
        LessonRecord lessonRecord = lessonRecordService.getById(id);
        return Result.success(lessonRecord);
    }

    @PostMapping
    public Result<Boolean> add(@RequestBody LessonRecord lessonRecord) {
        boolean save = lessonRecordService.save(lessonRecord);
        return save ? Result.success(true) : Result.error("添加失败");
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody LessonRecord lessonRecord) {
        boolean update = lessonRecordService.updateById(lessonRecord);
        return update ? Result.success(true) : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean remove = lessonRecordService.removeById(id);
        return remove ? Result.success(true) : Result.error("删除失败");
    }
}
