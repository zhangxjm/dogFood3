package com.calligraphy.training.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.calligraphy.training.common.Result;
import com.calligraphy.training.entity.Course;
import com.calligraphy.training.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/course")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    @GetMapping("/list")
    public Result<Page<Course>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer courseType,
            @RequestParam(required = false) Integer status) {
        Page<Course> result = courseService.pageList(page, size, name, courseType, status);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Course> getById(@PathVariable Long id) {
        Course course = courseService.getById(id);
        return Result.success(course);
    }

    @PostMapping
    public Result<Boolean> save(@RequestBody Course course) {
        boolean result = courseService.save(course);
        return Result.success(result);
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody Course course) {
        boolean result = courseService.updateById(course);
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean result = courseService.removeById(id);
        return Result.success(result);
    }

    @DeleteMapping("/batch")
    public Result<Boolean> deleteBatch(@RequestBody List<Long> ids) {
        boolean result = courseService.removeByIds(ids);
        return Result.success(result);
    }
}