package com.coffeeshop.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.coffeeshop.entity.Category;
import com.coffeeshop.mapper.CategoryMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CategoryService extends ServiceImpl<CategoryMapper, Category> {

    public List<Category> getAllActive() {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getStatus, 1)
               .eq(Category::getDeleted, 0)
               .orderByAsc(Category::getSort);
        return list(wrapper);
    }

    public boolean saveCategory(Category category) {
        if (category.getId() == null) {
            category.setCreateTime(LocalDateTime.now());
            category.setStatus(1);
            category.setDeleted(0);
        }
        category.setUpdateTime(LocalDateTime.now());
        return saveOrUpdate(category);
    }

    public boolean deleteCategory(Long id) {
        Category category = getById(id);
        if (category != null) {
            category.setDeleted(1);
            category.setUpdateTime(LocalDateTime.now());
            return updateById(category);
        }
        return false;
    }
}