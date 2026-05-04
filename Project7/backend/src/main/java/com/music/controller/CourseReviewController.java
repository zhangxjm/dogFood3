package com.music.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.common.Result;
import com.music.entity.CourseReview;
import com.music.service.CourseReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/review")
public class CourseReviewController {

    @Autowired
    private CourseReviewService courseReviewService;

    @GetMapping("/list")
    public Result<List<CourseReview>> list(
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) Long studentId) {
        LambdaQueryWrapper<CourseReview> wrapper = new LambdaQueryWrapper<>();
        if (courseId != null) {
            wrapper.eq(CourseReview::getCourseId, courseId);
        }
        if (studentId != null) {
            wrapper.eq(CourseReview::getStudentId, studentId);
        }
        wrapper.orderByDesc(CourseReview::getCreateTime);
        List<CourseReview> list = courseReviewService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<Page<CourseReview>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long courseId) {
        Page<CourseReview> page = new Page<>(current, size);
        LambdaQueryWrapper<CourseReview> wrapper = new LambdaQueryWrapper<>();
        if (courseId != null) {
            wrapper.eq(CourseReview::getCourseId, courseId);
        }
        wrapper.orderByDesc(CourseReview::getCreateTime);
        Page<CourseReview> result = courseReviewService.page(page, wrapper);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<CourseReview> getById(@PathVariable Long id) {
        CourseReview courseReview = courseReviewService.getById(id);
        return Result.success(courseReview);
    }

    @PostMapping
    public Result<Boolean> add(@RequestBody CourseReview courseReview) {
        boolean save = courseReviewService.save(courseReview);
        return save ? Result.success(true) : Result.error("添加失败");
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody CourseReview courseReview) {
        boolean update = courseReviewService.updateById(courseReview);
        return update ? Result.success(true) : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean remove = courseReviewService.removeById(id);
        return remove ? Result.success(true) : Result.error("删除失败");
    }
}
