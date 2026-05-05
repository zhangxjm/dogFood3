package com.employee.training.controller;

import com.employee.training.common.Result;
import com.employee.training.entity.CourseCategory;
import com.employee.training.service.CourseCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CourseCategoryController {

    private final CourseCategoryService courseCategoryService;

    @GetMapping("/public/course-categories/tree")
    public Result<List<CourseCategory>> getCategoryTree() {
        return Result.success(courseCategoryService.getCategoryTree());
    }

    @GetMapping("/admin/course-categories")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<CourseCategory>> list() {
        return Result.success(courseCategoryService.list());
    }

    @PostMapping("/admin/course-categories")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> create(@RequestBody CourseCategory category) {
        category.setId(null);
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        if (category.getSortOrder() == null) {
            category.setSortOrder(0);
        }
        if (category.getStatus() == null) {
            category.setStatus(1);
        }
        courseCategoryService.save(category);
        return Result.success();
    }

    @PutMapping("/admin/course-categories/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> update(@PathVariable Long id, @RequestBody CourseCategory category) {
        category.setId(id);
        courseCategoryService.updateById(category);
        return Result.success();
    }

    @DeleteMapping("/admin/course-categories/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) {
        courseCategoryService.removeById(id);
        return Result.success();
    }
}
