package com.express.controller;

import com.express.common.Result;
import com.express.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StatisticsController {
    
    private final StatisticsService statisticsService;
    
    @GetMapping("/today")
    public Result<Map<String, Object>> getTodayStatistics() {
        Map<String, Object> stats = statisticsService.getTodayStatistics();
        return Result.success(stats);
    }
    
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboardStats() {
        Map<String, Object> stats = statisticsService.getDashboardStats();
        return Result.success(stats);
    }
}
