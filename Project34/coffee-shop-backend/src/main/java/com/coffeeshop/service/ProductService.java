package com.coffeeshop.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.coffeeshop.entity.Product;
import com.coffeeshop.mapper.ProductMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProductService extends ServiceImpl<ProductMapper, Product> {

    public List<Product> getByCategoryId(Long categoryId) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getCategoryId, categoryId)
               .eq(Product::getStatus, 1)
               .eq(Product::getDeleted, 0)
               .orderByAsc(Product::getSort);
        return list(wrapper);
    }

    public List<Product> getAllActive() {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1)
               .eq(Product::getDeleted, 0)
               .orderByAsc(Product::getSort);
        return list(wrapper);
    }

    public boolean saveProduct(Product product) {
        if (product.getId() == null) {
            product.setCreateTime(LocalDateTime.now());
            product.setStatus(1);
            product.setDeleted(0);
        }
        product.setUpdateTime(LocalDateTime.now());
        return saveOrUpdate(product);
    }

    public boolean deleteProduct(Long id) {
        Product product = getById(id);
        if (product != null) {
            product.setDeleted(1);
            product.setUpdateTime(LocalDateTime.now());
            return updateById(product);
        }
        return false;
    }
}