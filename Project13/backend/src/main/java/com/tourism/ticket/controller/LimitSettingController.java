package com.tourism.ticket.controller;

import com.tourism.ticket.common.Result;
import com.tourism.ticket.entity.DailyQuota;
import com.tourism.ticket.entity.LimitSetting;
import com.tourism.ticket.service.LimitSettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/limit-setting")
@RequiredArgsConstructor
public class LimitSettingController {

    private final LimitSettingService limitSettingService;

    @GetMapping("/{attractionId}")
    public Result<LimitSetting> getByAttraction(@PathVariable Long attractionId) {
        return limitSettingService.getByAttraction(attractionId);
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> update(@RequestBody LimitSetting setting) {
        return limitSettingService.update(setting);
    }

    @GetMapping("/daily-quota")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<DailyQuota>> getDailyQuotaList(
            @RequestParam(required = false) Long attractionId,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        return limitSettingService.getDailyQuotaList(attractionId, startDate, endDate);
    }
}