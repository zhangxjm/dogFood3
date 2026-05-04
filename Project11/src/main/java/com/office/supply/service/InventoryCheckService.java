package com.office.supply.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.office.supply.entity.InventoryCheck;

public interface InventoryCheckService extends IService<InventoryCheck> {
    
    String generateCheckNo();
    
    void createCheck(InventoryCheck inventoryCheck, Long operatorId);
    
    void confirmCheck(Long id, Long operatorId);
    
    Page<InventoryCheck> getPage(Integer pageNum, Integer pageSize);
}