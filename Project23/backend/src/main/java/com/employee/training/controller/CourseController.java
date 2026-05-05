package com.employee.training.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.employee.training.common.PageResult;
import com.employee.training.common.Result;
import com.employee.training.entity.Course;
import com.employee.training.entity.User;
import com.employee.training.service.CourseService;
import com.employee.training.service.UserCourseService;
import com.employee.training.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;
    private final UserService userService;
    private final UserCourseService userCourseService;

    @GetMapping("/public/courses")
    public Result<PageResult<Course>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String courseName,
            @RequestParam(required = false) Long categoryId) {
        
        Page<Course> page = new Page<>(current, size);
        Page<Course> resultPage = courseService.pageWithCategory(page, courseName, categoryId);
        
        PageResult<Course> result = new PageResult<>();
        result.setRecords(resultPage.getRecords());
        result.setTotal(resultPage.getTotal());
        result.setSize(resultPage.getSize());
        result.setCurrent(resultPage.getCurrent());
        result.setPages(resultPage.getPages());
        
        return Result.success(result);
    }

    @GetMapping("/public/courses/{id}")
    public Result<Course> getById(@PathVariable Long id) {
        Course course = courseService.getDetail(id);
        if (course == null) {
            return Result.error("课程不存在");
        }
        courseService.incrementViewCount(id);
        
        User currentUser = userService.getCurrentUser();
        if (currentUser != null) {
            var userCourse = userCourseService.getByUserIdAndCourseId(currentUser.getId(), id);
            if (userCourse != null) {
                course.setProgress(userCourse.getProgress());
            }
        }
        
        return Result.success(course);
    }

    @GetMapping("/admin/courses")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<PageResult<Course>> listAdmin(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String courseName,
            @RequestParam(required = false) Long categoryId) {
        
        return list(current, size, courseName, categoryId);
    }

    @PostMapping("/admin/courses")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> create(@RequestBody Course course) {
        course.setId(null);
        course.setViewCount(0);
        if (course.getSortOrder() == null) {
            course.setSortOrder(0);
        }
        if (course.getStatus() == null) {
            course.setStatus(1);
        }
        
        User currentUser = userService.getCurrentUser();
        if (currentUser != null) {
            course.setCreateUserId(currentUser.getId());
        }
        
        courseService.save(course);
        return Result.success();
    }

    @PutMapping("/admin/courses/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> update(@PathVariable Long id, @RequestBody Course course) {
        course.setId(id);
        courseService.updateById(course);
        return Result.success();
    }

    @DeleteMapping("/admin/courses/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) {
        courseService.removeById(id);
        return Result.success();
    }

    @PostMapping("/user/courses/{id}/start")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<Void> startLearn(@PathVariable Long id) {
        userCourseService.startLearn(id);
        return Result.success();
    }

    @PostMapping("/user/courses/{id}/progress")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<Void> updateProgress(@PathVariable Long id, 
                                        @RequestParam(required = false) Integer progress,
                                        @RequestParam(required = false) Integer learnDuration) {
        userCourseService.updateProgress(id, progress, learnDuration);
        return Result.success();
    }

    @GetMapping("/user/my-courses")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public Result<PageResult<Course>> getMyCourses(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer isCompleted) {
        
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return Result.error(401, "未登录");
        }
        
        Page<Course> page = new Page<>(current, size);
        var userCoursePage = userCourseService.pageUserCourses(
                new Page<>(current, size), currentUser.getId(), isCompleted);
        
        PageResult<Course> result = new PageResult<>();
        result.setTotal(userCoursePage.getTotal());
        result.setSize(userCoursePage.getSize());
        result.setCurrent(userCoursePage.getCurrent());
        result.setPages(userCoursePage.getPages());
        
        return Result.success(result);
    }
}
