package com.carmaint.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carmaint.common.PageQuery;
import com.carmaint.common.Result;
import com.carmaint.entity.CarModel;
import com.carmaint.service.CarModelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "车系型号管理")
@RestController
@RequestMapping("/api/model")
@RequiredArgsConstructor
public class CarModelController {

    private final CarModelService carModelService;

    @Operation(summary = "分页查询型号")
    @GetMapping("/page")
    public Result<List<CarModel>> page(PageQuery pageQuery,
                                         @RequestParam(required = false) Long brandId,
                                         @RequestParam(required = false) String modelName) {
        Page<CarModel> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<CarModel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(brandId != null, CarModel::getBrandId, brandId)
                .like(StringUtils.hasText(modelName), CarModel::getModelName, modelName)
                .orderByAsc(CarModel::getSortOrder);
        Page<CarModel> result = carModelService.page(page, wrapper);
        return Result.success(result.getRecords(), result.getTotal());
    }

    @Operation(summary = "根据品牌ID查询型号")
    @GetMapping("/list/{brandId}")
    public Result<List<CarModel>> listByBrand(@PathVariable Long brandId) {
        List<CarModel> list = carModelService.list(
                new LambdaQueryWrapper<CarModel>()
                        .eq(CarModel::getBrandId, brandId)
                        .eq(CarModel::getStatus, 1)
                        .orderByAsc(CarModel::getSortOrder)
        );
        return Result.success(list);
    }

    @Operation(summary = "根据ID查询型号")
    @GetMapping("/{id}")
    public Result<CarModel> getById(@PathVariable Long id) {
        CarModel model = carModelService.getById(id);
        return Result.success(model);
    }

    @Operation(summary = "新型号")
    @PostMapping
    public Result<Void> save(@RequestBody CarModel carModel) {
        carModelService.save(carModel);
        return Result.success();
    }

    @Operation(summary = "更新型号")
    @PutMapping
    public Result<Void> update(@RequestBody CarModel carModel) {
        carModelService.updateById(carModel);
        return Result.success();
    }

    @Operation(summary = "删除型号")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        carModelService.removeById(id);
        return Result.success();
    }
}
