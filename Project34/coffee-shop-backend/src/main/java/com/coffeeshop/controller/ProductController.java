package com.coffeeshop.controller;

import com.coffeeshop.config.Result;
import com.coffeeshop.entity.Product;
import com.coffeeshop.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping("/list")
    public Result<List<Product>> list() {
        List<Product> products = productService.getAllActive();
        return Result.success(products);
    }

    @GetMapping("/category/{categoryId}")
    public Result<List<Product>> getByCategory(@PathVariable Long categoryId) {
        List<Product> products = productService.getByCategoryId(categoryId);
        return Result.success(products);
    }

    @GetMapping("/{id}")
    public Result<Product> getById(@PathVariable Long id) {
        Product product = productService.getById(id);
        return Result.success(product);
    }

    @PostMapping("/save")
    public Result<Boolean> save(@RequestBody Product product) {
        boolean result = productService.saveProduct(product);
        return result ? Result.success(true) : Result.error("保存失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean result = productService.deleteProduct(id);
        return result ? Result.success(true) : Result.error("删除失败");
    }
}