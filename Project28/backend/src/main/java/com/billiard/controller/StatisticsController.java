package com.billiard.controller;

import com.billiard.common.Result;
import com.billiard.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping("/today")
    public Result<Map<String, Object>> today() {
        Map<String, Object> result = statisticsService.getTodayStatistics();
        return Result.success(result);
    }

    @GetMapping("/range")
    public Result<Map<String, Object>> dateRange(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        Map<String, Object> result = statisticsService.getDateRangeStatistics(startDate, endDate);
        return Result.success(result);
    }

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        Map<String, Object> result = statisticsService.getDashboardStatistics();
        return Result.success(result);
    }
}
