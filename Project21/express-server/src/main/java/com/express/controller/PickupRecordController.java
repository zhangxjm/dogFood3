package com.express.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.express.common.Result;
import com.express.entity.PickupRecord;
import com.express.service.PickupRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pickup-record")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PickupRecordController {
    
    private final PickupRecordService pickupRecordService;
    
    @GetMapping("/{id}")
    public Result<PickupRecord> getById(@PathVariable Long id) {
        PickupRecord record = pickupRecordService.getById(id);
        return Result.success(record);
    }
    
    @GetMapping("/page")
    public Result<Page<PickupRecord>> pageQuery(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword) {
        Page<PickupRecord> page = pickupRecordService.pageQuery(pageNum, pageSize, keyword);
        return Result.success(page);
    }
}
