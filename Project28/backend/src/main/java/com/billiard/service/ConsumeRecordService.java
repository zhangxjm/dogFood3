package com.billiard.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.billiard.entity.ConsumeRecord;

import java.time.LocalDateTime;

public interface ConsumeRecordService extends IService<ConsumeRecord> {
    
    Page<ConsumeRecord> pageRecord(Integer current, Integer size, Long memberId, Long tableId,
                                    LocalDateTime startTime, LocalDateTime endTime);
}
