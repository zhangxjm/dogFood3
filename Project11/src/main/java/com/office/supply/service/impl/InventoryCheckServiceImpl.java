package com.office.supply.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.office.supply.entity.Inventory;
import com.office.supply.entity.InventoryCheck;
import com.office.supply.mapper.InventoryCheckMapper;
import com.office.supply.mapper.InventoryMapper;
import com.office.supply.service.InventoryCheckService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InventoryCheckServiceImpl extends ServiceImpl<InventoryCheckMapper, InventoryCheck> implements InventoryCheckService {

    private final InventoryCheckMapper inventoryCheckMapper;
    private final InventoryMapper inventoryMapper;

    @Override
    public String generateCheckNo() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String timestamp = LocalDateTime.now().format(formatter);
        String uuid = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        return "IC" + timestamp + uuid;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createCheck(InventoryCheck inventoryCheck, Long operatorId) {
        Inventory inventory = inventoryMapper.selectOne(
            new LambdaQueryWrapper<Inventory>().eq(Inventory::getSupplyId, inventoryCheck.getSupplyId())
        );
        
        int bookQuantity = inventory != null ? inventory.getQuantity() : 0;
        int diffQuantity = inventoryCheck.getActualQuantity() - bookQuantity;
        BigDecimal diffAmount = inventory != null 
            ? BigDecimal.valueOf(diffQuantity).multiply(inventory.getUnitPrice())
            : BigDecimal.ZERO;
        
        inventoryCheck.setCheckNo(generateCheckNo());
        inventoryCheck.setBookQuantity(bookQuantity);
        inventoryCheck.setDiffQuantity(diffQuantity);
        inventoryCheck.setDiffAmount(diffAmount);
        inventoryCheck.setCheckDate(LocalDate.now());
        inventoryCheck.setCheckBy(operatorId);
        inventoryCheck.setStatus(0);
        save(inventoryCheck);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmCheck(Long id, Long operatorId) {
        InventoryCheck inventoryCheck = getById(id);
        if (inventoryCheck == null || inventoryCheck.getStatus() != 0) {
            throw new RuntimeException("盘点单状态不正确");
        }
        
        inventoryCheck.setStatus(1);
        updateById(inventoryCheck);
        
        if (inventoryCheck.getDiffQuantity() != 0) {
            Inventory inventory = inventoryMapper.selectOne(
                new LambdaQueryWrapper<Inventory>().eq(Inventory::getSupplyId, inventoryCheck.getSupplyId())
            );
            
            if (inventory != null) {
                inventory.setQuantity(inventoryCheck.getActualQuantity());
                inventory.setTotalValue(
                    inventory.getUnitPrice().multiply(BigDecimal.valueOf(inventoryCheck.getActualQuantity()))
                );
                inventory.setLastInTime(LocalDateTime.now());
                inventoryMapper.updateById(inventory);
            }
        }
    }

    @Override
    public Page<InventoryCheck> getPage(Integer pageNum, Integer pageSize) {
        Page<InventoryCheck> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<InventoryCheck> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(InventoryCheck::getCreateTime);
        return page(page, wrapper);
    }
}