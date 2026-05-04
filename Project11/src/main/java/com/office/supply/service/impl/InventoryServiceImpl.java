package com.office.supply.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.office.supply.entity.Inventory;
import com.office.supply.entity.Supply;
import com.office.supply.mapper.InventoryMapper;
import com.office.supply.mapper.SupplyMapper;
import com.office.supply.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl extends ServiceImpl<InventoryMapper, Inventory> implements InventoryService {

    private final InventoryMapper inventoryMapper;
    private final SupplyMapper supplyMapper;

    @Override
    public Inventory getBySupplyId(Long supplyId) {
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Inventory::getSupplyId, supplyId);
        return getOne(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addStock(Long supplyId, Integer quantity, BigDecimal unitPrice) {
        Inventory inventory = getBySupplyId(supplyId);
        if (inventory == null) {
            inventory = new Inventory();
            inventory.setSupplyId(supplyId);
            inventory.setQuantity(quantity);
            inventory.setUnitPrice(unitPrice);
            inventory.setTotalValue(unitPrice.multiply(BigDecimal.valueOf(quantity)));
            inventory.setLastInTime(LocalDateTime.now());
            save(inventory);
        } else {
            inventory.setQuantity(inventory.getQuantity() + quantity);
            BigDecimal oldTotal = inventory.getTotalValue();
            BigDecimal newTotal = oldTotal.add(unitPrice.multiply(BigDecimal.valueOf(quantity)));
            int newQuantity = inventory.getQuantity();
            inventory.setUnitPrice(newTotal.divide(BigDecimal.valueOf(newQuantity), 2, BigDecimal.ROUND_HALF_UP));
            inventory.setTotalValue(newTotal);
            inventory.setLastInTime(LocalDateTime.now());
            updateById(inventory);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deductStock(Long supplyId, Integer quantity) {
        Inventory inventory = getBySupplyId(supplyId);
        if (inventory == null || inventory.getQuantity() < quantity) {
            throw new RuntimeException("库存不足");
        }
        inventory.setQuantity(inventory.getQuantity() - quantity);
        inventory.setTotalValue(inventory.getUnitPrice().multiply(BigDecimal.valueOf(inventory.getQuantity())));
        inventory.setLastOutTime(LocalDateTime.now());
        updateById(inventory);
    }

    @Override
    public List<Inventory> getLowStockList() {
        return inventoryMapper.selectList(
            new LambdaQueryWrapper<Inventory>()
                .inSql(Inventory::getSupplyId, 
                    "SELECT id FROM supply WHERE min_stock > 0 AND " +
                    "(SELECT quantity FROM inventory WHERE supply_id = supply.id) <= min_stock")
        );
    }
}