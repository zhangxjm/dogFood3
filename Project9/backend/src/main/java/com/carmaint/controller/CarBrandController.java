package com.carmaint.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carmaint.common.PageQuery;
import com.carmaint.common.Result;
import com.carmaint.entity.CarBrand;
import com.carmaint.service.CarBrandService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "车型品牌管理")
@RestController
@RequestMapping("/api/brand")
@RequiredArgsConstructor
public class CarBrandController {

    private final CarBrandService carBrandService;

    @Operation(summary = "分页查询品牌")
    @GetMapping("/page")
    public Result<List<CarBrand>> page(PageQuery pageQuery,
                                         @RequestParam(required = false) String brandName,
                                         @RequestParam(required = false) Integer status) {
        Page<CarBrand> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<CarBrand> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(brandName), CarBrand::getBrandName, brandName)
                .eq(status != null, CarBrand::getStatus, status)
                .orderByAsc(CarBrand::getSortOrder);
        Page<CarBrand> result = carBrandService.page(page, wrapper);
        return Result.success(result.getRecords(), result.getTotal());
    }

    @Operation(summary = "查询所有启用品牌")
    @GetMapping("/list")
    public Result<List<CarBrand>> list() {
        List<CarBrand> list = carBrandService.list(
                new LambdaQueryWrapper<CarBrand>()
                        .eq(CarBrand::getStatus, 1)
                        .orderByAsc(CarBrand::getSortOrder)
        );
        return Result.success(list);
    }

    @Operation(summary = "根据ID查询品牌")
    @GetMapping("/{id}")
    public Result<CarBrand> getById(@PathVariable Long id) {
        CarBrand brand = carBrandService.getById(id);
        return Result.success(brand);
    }

    @Operation(summary = "新增品牌")
    @PostMapping
    public Result<Void> save(@RequestBody CarBrand carBrand) {
        carBrandService.save(carBrand);
        return Result.success();
    }

    @Operation(summary = "更新品牌")
    @PutMapping
    public Result<Void> update(@RequestBody CarBrand carBrand) {
        carBrandService.updateById(carBrand);
        return Result.success();
    }

    @Operation(summary = "删除品牌")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        carBrandService.removeById(id);
        return Result.success();
    }
}
