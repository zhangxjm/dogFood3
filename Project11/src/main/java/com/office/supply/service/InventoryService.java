package com.office.supply.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.office.supply.entity.Inventory;
import java.util.List;

public interface InventoryService extends IService<Inventory> {
    
    Inventory getBySupplyId(Long supplyId);
    
    void addStock(Long supplyId, Integer quantity, java.math.BigDecimal unitPrice);
    
    void deductStock(Long supplyId, Integer quantity);
    
    List<Inventory> getLowStockList();
}