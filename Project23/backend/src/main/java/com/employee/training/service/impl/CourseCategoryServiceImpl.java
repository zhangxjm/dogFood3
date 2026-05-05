package com.employee.training.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.employee.training.entity.CourseCategory;
import com.employee.training.mapper.CourseCategoryMapper;
import com.employee.training.service.CourseCategoryService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CourseCategoryServiceImpl extends ServiceImpl<CourseCategoryMapper, CourseCategory> implements CourseCategoryService {

    @Override
    public List<CourseCategory> getCategoryTree() {
        List<CourseCategory> allCategories = this.list(new LambdaQueryWrapper<CourseCategory>()
                .eq(CourseCategory::getStatus, 1)
                .orderByAsc(CourseCategory::getSortOrder)
                .orderByAsc(CourseCategory::getId));

        Map<Long, List<CourseCategory>> parentMap = allCategories.stream()
                .collect(Collectors.groupingBy(CourseCategory::getParentId));

        List<CourseCategory> rootCategories = parentMap.getOrDefault(0L, new ArrayList<>());
        
        for (CourseCategory category : rootCategories) {
            buildChildren(category, parentMap);
        }

        return rootCategories;
    }

    private void buildChildren(CourseCategory parent, Map<Long, List<CourseCategory>> parentMap) {
        List<CourseCategory> children = parentMap.getOrDefault(parent.getId(), new ArrayList<>());
        parent.setChildren(children);
        
        for (CourseCategory child : children) {
            buildChildren(child, parentMap);
        }
    }
}
