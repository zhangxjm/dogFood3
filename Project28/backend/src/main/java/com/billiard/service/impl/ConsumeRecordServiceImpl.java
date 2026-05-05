package com.billiard.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.billiard.entity.ConsumeRecord;
import com.billiard.mapper.ConsumeRecordMapper;
import com.billiard.service.ConsumeRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConsumeRecordServiceImpl extends ServiceImpl<ConsumeRecordMapper, ConsumeRecord> implements ConsumeRecordService {

    @Override
    public Page<ConsumeRecord> pageRecord(Integer current, Integer size, Long memberId, Long tableId,
                                            LocalDateTime startTime, LocalDateTime endTime) {
        Page<ConsumeRecord> page = new Page<>(current, size);
        LambdaQueryWrapper<ConsumeRecord> wrapper = new LambdaQueryWrapper<>();
        
        if (memberId != null) {
            wrapper.eq(ConsumeRecord::getMemberId, memberId);
        }
        if (tableId != null) {
            wrapper.eq(ConsumeRecord::getTableId, tableId);
        }
        if (startTime != null) {
            wrapper.ge(ConsumeRecord::getCreateTime, startTime);
        }
        if (endTime != null) {
            wrapper.le(ConsumeRecord::getCreateTime, endTime);
        }
        wrapper.orderByDesc(ConsumeRecord::getCreateTime);
        
        return this.page(page, wrapper);
    }
}
