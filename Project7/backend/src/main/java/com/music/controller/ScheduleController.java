package com.music.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.common.Result;
import com.music.entity.Schedule;
import com.music.service.ScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/schedule")
public class ScheduleController {

    @Autowired
    private ScheduleService scheduleService;

    @GetMapping("/list")
    public Result<List<Schedule>> list(
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) Long teacherId) {
        LambdaQueryWrapper<Schedule> wrapper = new LambdaQueryWrapper<>();
        if (classId != null) {
            wrapper.eq(Schedule::getClassId, classId);
        }
        if (teacherId != null) {
            wrapper.eq(Schedule::getTeacherId, teacherId);
        }
        wrapper.orderByAsc(Schedule::getDayOfWeek);
        wrapper.orderByAsc(Schedule::getStartTime);
        List<Schedule> list = scheduleService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<Page<Schedule>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long classId) {
        Page<Schedule> page = new Page<>(current, size);
        LambdaQueryWrapper<Schedule> wrapper = new LambdaQueryWrapper<>();
        if (classId != null) {
            wrapper.eq(Schedule::getClassId, classId);
        }
        wrapper.orderByDesc(Schedule::getCreateTime);
        Page<Schedule> result = scheduleService.page(page, wrapper);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Schedule> getById(@PathVariable Long id) {
        Schedule schedule = scheduleService.getById(id);
        return Result.success(schedule);
    }

    @PostMapping
    public Result<Boolean> add(@RequestBody Schedule schedule) {
        boolean save = scheduleService.save(schedule);
        return save ? Result.success(true) : Result.error("添加失败");
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody Schedule schedule) {
        boolean update = scheduleService.updateById(schedule);
        return update ? Result.success(true) : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean remove = scheduleService.removeById(id);
        return remove ? Result.success(true) : Result.error("删除失败");
    }
}
