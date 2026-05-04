package com.office.supply.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.office.supply.entity.PurchaseRecord;

public interface PurchaseRecordService extends IService<PurchaseRecord> {
    
    String generatePurchaseNo();
    
    void createPurchase(PurchaseRecord purchaseRecord, Long operatorId);
    
    Page<PurchaseRecord> getPage(Integer pageNum, Integer pageSize);
}