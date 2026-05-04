package com.tourism.ticket.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tourism.ticket.common.PageResult;
import com.tourism.ticket.common.Result;
import com.tourism.ticket.entity.Attraction;
import com.tourism.ticket.entity.LimitSetting;
import com.tourism.ticket.mapper.AttractionMapper;
import com.tourism.ticket.mapper.LimitSettingMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AttractionService {

    private final AttractionMapper attractionMapper;
    private final LimitSettingMapper limitSettingMapper;

    public Result<List<Attraction>> list() {
        List<Attraction> list = attractionMapper.selectList(
                new LambdaQueryWrapper<Attraction>()
                        .eq(Attraction::getStatus, 1)
                        .eq(Attraction::getDeleted, 0)
                        .orderByAsc(Attraction::getSort)
                        .orderByDesc(Attraction::getCreateTime)
        );
        return Result.success(list);
    }

    public Result<PageResult<Attraction>> page(Long current, Long size, String name) {
        Page<Attraction> page = new Page<>(current, size);
        LambdaQueryWrapper<Attraction> wrapper = new LambdaQueryWrapper<Attraction>()
                .like(name != null && !name.isEmpty(), Attraction::getName, name)
                .eq(Attraction::getDeleted, 0)
                .orderByAsc(Attraction::getSort)
                .orderByDesc(Attraction::getCreateTime);
        
        Page<Attraction> result = attractionMapper.selectPage(page, wrapper);
        
        PageResult<Attraction> pageResult = new PageResult<>();
        pageResult.setRecords(result.getRecords());
        pageResult.setTotal(result.getTotal());
        pageResult.setSize(result.getSize());
        pageResult.setCurrent(result.getCurrent());
        pageResult.setPages(result.getPages());
        
        return Result.success(pageResult);
    }

    public Result<Attraction> getById(Long id) {
        Attraction attraction = attractionMapper.selectById(id);
        if (attraction == null || attraction.getDeleted() == 1) {
            return Result.error("景点不存在");
        }
        return Result.success(attraction);
    }

    @Transactional
    public Result<?> create(Attraction attraction) {
        attraction.setCreateTime(LocalDateTime.now());
        attraction.setUpdateTime(LocalDateTime.now());
        attraction.setDeleted(0);
        if (attraction.getStatus() == null) {
            attraction.setStatus(1);
        }
        if (attraction.getSort() == null) {
            attraction.setSort(0);
        }
        attractionMapper.insert(attraction);
        
        LimitSetting limitSetting = new LimitSetting();
        limitSetting.setAttractionId(attraction.getId());
        limitSetting.setDailyQuota(10000);
        limitSetting.setMaxPerOrder(10);
        limitSetting.setAdvanceBookingDays(7);
        limitSetting.setCancelHours(24);
        limitSetting.setCreateTime(LocalDateTime.now());
        limitSetting.setUpdateTime(LocalDateTime.now());
        limitSettingMapper.insert(limitSetting);
        
        return Result.success();
    }

    @Transactional
    public Result<?> update(Attraction attraction) {
        Attraction existing = attractionMapper.selectById(attraction.getId());
        if (existing == null || existing.getDeleted() == 1) {
            return Result.error("景点不存在");
        }
        attraction.setUpdateTime(LocalDateTime.now());
        attractionMapper.updateById(attraction);
        return Result.success();
    }

    @Transactional
    public Result<?> delete(Long id) {
        Attraction attraction = attractionMapper.selectById(id);
        if (attraction == null || attraction.getDeleted() == 1) {
            return Result.error("景点不存在");
        }
        attraction.setDeleted(1);
        attraction.setUpdateTime(LocalDateTime.now());
        attractionMapper.updateById(attraction);
        return Result.success();
    }
}