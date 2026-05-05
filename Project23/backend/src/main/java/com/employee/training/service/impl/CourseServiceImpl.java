package com.employee.training.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.employee.training.entity.Course;
import com.employee.training.entity.CourseCategory;
import com.employee.training.mapper.CourseMapper;
import com.employee.training.service.CourseCategoryService;
import com.employee.training.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl extends ServiceImpl<CourseMapper, Course> implements CourseService {

    private final CourseCategoryService courseCategoryService;

    @Override
    public Page<Course> pageWithCategory(Page<Course> page, String courseName, Long categoryId) {
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<Course>()
                .eq(Course::getStatus, 1)
                .like(StringUtils.hasText(courseName), Course::getCourseName, courseName)
                .eq(categoryId != null, Course::getCategoryId, categoryId)
                .orderByAsc(Course::getSortOrder)
                .orderByDesc(Course::getCreateTime);

        Page<Course> resultPage = this.page(page, wrapper);

        if (!resultPage.getRecords().isEmpty()) {
            List<Long> categoryIds = resultPage.getRecords().stream()
                    .map(Course::getCategoryId)
                    .filter(id -> id != null)
                    .distinct()
                    .collect(Collectors.toList());

            if (!categoryIds.isEmpty()) {
                Map<Long, CourseCategory> categoryMap = courseCategoryService.listByIds(categoryIds).stream()
                        .collect(Collectors.toMap(CourseCategory::getId, Function.identity()));

                resultPage.getRecords().forEach(course -> {
                    if (course.getCategoryId() != null && categoryMap.containsKey(course.getCategoryId())) {
                        course.setCategoryName(categoryMap.get(course.getCategoryId()).getCategoryName());
                    }
                });
            }
        }

        return resultPage;
    }

    @Override
    public Course getDetail(Long id) {
        Course course = this.getById(id);
        if (course != null && course.getCategoryId() != null) {
            CourseCategory category = courseCategoryService.getById(course.getCategoryId());
            if (category != null) {
                course.setCategoryName(category.getCategoryName());
            }
        }
        return course;
    }

    @Override
    public void incrementViewCount(Long id) {
        Course course = this.getById(id);
        if (course != null) {
            course.setViewCount(course.getViewCount() == null ? 1 : course.getViewCount() + 1);
            this.updateById(course);
        }
    }
}
