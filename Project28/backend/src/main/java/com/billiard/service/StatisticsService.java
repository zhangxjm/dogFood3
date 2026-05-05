package com.billiard.service;

import java.time.LocalDate;
import java.util.Map;

public interface StatisticsService {
    
    Map<String, Object> getTodayStatistics();
    
    Map<String, Object> getDateRangeStatistics(LocalDate startDate, LocalDate endDate);
    
    Map<String, Object> getDashboardStatistics();
}
