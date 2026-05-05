package com.coffeeshop.controller;

import com.coffeeshop.config.Result;
import com.coffeeshop.entity.Category;
import com.coffeeshop.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping("/list")
    public Result<List<Category>> list() {
        List<Category> categories = categoryService.getAllActive();
        return Result.success(categories);
    }

    @GetMapping("/{id}")
    public Result<Category> getById(@PathVariable Long id) {
        Category category = categoryService.getById(id);
        return Result.success(category);
    }

    @PostMapping("/save")
    public Result<Boolean> save(@RequestBody Category category) {
        boolean result = categoryService.saveCategory(category);
        return result ? Result.success(true) : Result.error("保存失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean result = categoryService.deleteCategory(id);
        return result ? Result.success(true) : Result.error("删除失败");
    }
}