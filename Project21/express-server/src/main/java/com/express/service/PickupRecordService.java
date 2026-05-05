package com.express.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.express.entity.PickupRecord;
import com.express.mapper.PickupRecordMapper;
import org.springframework.stereotype.Service;

@Service
public class PickupRecordService extends ServiceImpl<PickupRecordMapper, PickupRecord> {
    
    public Page<PickupRecord> pageQuery(Integer pageNum, Integer pageSize, String keyword) {
        Page<PickupRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<PickupRecord> wrapper = new LambdaQueryWrapper<>();
        
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w
                    .like(PickupRecord::getTrackingNumber, keyword)
                    .or().like(PickupRecord::getPickupCode, keyword)
                    .or().like(PickupRecord::getReceiverName, keyword)
                    .or().like(PickupRecord::getPickupPersonName, keyword)
            );
        }
        wrapper.orderByDesc(PickupRecord::getPickupTime);
        
        return this.page(page, wrapper);
    }
}
