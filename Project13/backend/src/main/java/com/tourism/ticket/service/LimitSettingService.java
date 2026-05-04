package com.tourism.ticket.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tourism.ticket.common.PageResult;
import com.tourism.ticket.common.Result;
import com.tourism.ticket.entity.DailyQuota;
import com.tourism.ticket.entity.LimitSetting;
import com.tourism.ticket.mapper.DailyQuotaMapper;
import com.tourism.ticket.mapper.LimitSettingMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LimitSettingService {

    private final LimitSettingMapper limitSettingMapper;
    private final DailyQuotaMapper dailyQuotaMapper;

    public Result<LimitSetting> getByAttraction(Long attractionId) {
        LimitSetting setting = limitSettingMapper.selectOne(
                new LambdaQueryWrapper<LimitSetting>().eq(LimitSetting::getAttractionId, attractionId)
        );
        return Result.success(setting);
    }

    @Transactional
    public Result<?> update(LimitSetting setting) {
        LimitSetting existing = limitSettingMapper.selectById(setting.getId());
        if (existing == null) {
            return Result.error("限流设置不存在");
        }
        setting.setUpdateTime(LocalDateTime.now());
        limitSettingMapper.updateById(setting);
        return Result.success();
    }

    public Result<List<DailyQuota>> getDailyQuotaList(Long attractionId, LocalDate startDate, LocalDate endDate) {
        List<DailyQuota> list = dailyQuotaMapper.selectList(
                new LambdaQueryWrapper<DailyQuota>()
                        .eq(attractionId != null, DailyQuota::getAttractionId, attractionId)
                        .ge(startDate != null, DailyQuota::getDate, startDate)
                        .le(endDate != null, DailyQuota::getDate, endDate)
                        .orderByAsc(DailyQuota::getDate)
        );
        return Result.success(list);
    }
}