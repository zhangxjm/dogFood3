package com.billiard.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.billiard.common.Result;
import com.billiard.entity.ConsumeRecord;
import com.billiard.service.ConsumeRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/records")
@RequiredArgsConstructor
public class ConsumeRecordController {

    private final ConsumeRecordService consumeRecordService;

    @GetMapping
    public Result<Page<ConsumeRecord>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) Long tableId,
            @RequestParam(required = false) LocalDateTime startTime,
            @RequestParam(required = false) LocalDateTime endTime) {
        Page<ConsumeRecord> page = consumeRecordService.pageRecord(current, size, memberId, tableId, startTime, endTime);
        return Result.success(page);
    }
}
