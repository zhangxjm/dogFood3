package com.express.service;

import com.express.entity.ExpressPackage;
import com.express.mapper.ExpressPackageMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatisticsService {
    
    private final ExpressPackageMapper expressPackageMapper;
    
    public Map<String, Object> getTodayStatistics() {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);
        
        Map<String, Object> stats = new HashMap<>();
        
        long todayInCount = expressPackageMapper.selectCount(
            new LambdaQueryWrapper<ExpressPackage>()
                .ge(ExpressPackage::getInTime, startOfDay)
                .le(ExpressPackage::getInTime, endOfDay)
        );
        stats.put("todayInCount", todayInCount);
        
        long todayOutCount = expressPackageMapper.selectCount(
            new LambdaQueryWrapper<ExpressPackage>()
                .ge(ExpressPackage::getOutTime, startOfDay)
                .le(ExpressPackage::getOutTime, endOfDay)
        );
        stats.put("todayOutCount", todayOutCount);
        
        long inStorageCount = expressPackageMapper.selectCount(
            new LambdaQueryWrapper<ExpressPackage>()
                .eq(ExpressPackage::getStatus, ExpressPackage.STATUS_IN_STORAGE)
        );
        stats.put("inStorageCount", inStorageCount);
        
        long expiredCount = expressPackageMapper.selectCount(
            new LambdaQueryWrapper<ExpressPackage>()
                .eq(ExpressPackage::getStatus, ExpressPackage.STATUS_EXPIRED)
                .ge(ExpressPackage::getExpireTime, startOfDay.minusDays(1))
        );
        stats.put("expiredCount", expiredCount);
        
        return stats;
    }
    
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        
        long totalInCount = expressPackageMapper.selectCount(
            new LambdaQueryWrapper<ExpressPackage>()
                .isNotNull(ExpressPackage::getInTime)
        );
        stats.put("totalInCount", totalInCount);
        
        long totalOutCount = expressPackageMapper.selectCount(
            new LambdaQueryWrapper<ExpressPackage>()
                .eq(ExpressPackage::getStatus, ExpressPackage.STATUS_PICKED)
        );
        stats.put("totalOutCount", totalOutCount);
        
        long inStorageCount = expressPackageMapper.selectCount(
            new LambdaQueryWrapper<ExpressPackage>()
                .eq(ExpressPackage::getStatus, ExpressPackage.STATUS_IN_STORAGE)
        );
        stats.put("inStorageCount", inStorageCount);
        
        long pendingCount = expressPackageMapper.selectCount(
            new LambdaQueryWrapper<ExpressPackage>()
                .eq(ExpressPackage::getStatus, ExpressPackage.STATUS_PENDING)
        );
        stats.put("pendingCount", pendingCount);
        
        return stats;
    }
}
