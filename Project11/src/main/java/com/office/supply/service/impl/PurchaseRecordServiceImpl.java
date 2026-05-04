package com.office.supply.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.office.supply.entity.Inventory;
import com.office.supply.entity.PurchaseRecord;
import com.office.supply.mapper.InventoryMapper;
import com.office.supply.mapper.PurchaseRecordMapper;
import com.office.supply.service.PurchaseRecordService;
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
public class PurchaseRecordServiceImpl extends ServiceImpl<PurchaseRecordMapper, PurchaseRecord> implements PurchaseRecordService {

    private final PurchaseRecordMapper purchaseRecordMapper;
    private final InventoryMapper inventoryMapper;

    @Override
    public String generatePurchaseNo() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String timestamp = LocalDateTime.now().format(formatter);
        String uuid = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        return "PO" + timestamp + uuid;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createPurchase(PurchaseRecord purchaseRecord, Long operatorId) {
        purchaseRecord.setPurchaseNo(generatePurchaseNo());
        purchaseRecord.setPurchaseDate(LocalDate.now());
        purchaseRecord.setPurchaseBy(operatorId);
        purchaseRecord.setTotalAmount(
            purchaseRecord.getUnitPrice().multiply(BigDecimal.valueOf(purchaseRecord.getQuantity()))
        );
        save(purchaseRecord);
        
        Inventory inventory = inventoryMapper.selectOne(
            new LambdaQueryWrapper<Inventory>().eq(Inventory::getSupplyId, purchaseRecord.getSupplyId())
        );
        
        if (inventory == null) {
            inventory = new Inventory();
            inventory.setSupplyId(purchaseRecord.getSupplyId());
            inventory.setQuantity(purchaseRecord.getQuantity());
            inventory.setUnitPrice(purchaseRecord.getUnitPrice());
            inventory.setTotalValue(purchaseRecord.getTotalAmount());
            inventory.setLastInTime(LocalDateTime.now());
            inventoryMapper.insert(inventory);
        } else {
            int newQuantity = inventory.getQuantity() + purchaseRecord.getQuantity();
            BigDecimal newTotal = inventory.getTotalValue().add(purchaseRecord.getTotalAmount());
            inventory.setQuantity(newQuantity);
            inventory.setTotalValue(newTotal);
            inventory.setUnitPrice(newTotal.divide(BigDecimal.valueOf(newQuantity), 2, BigDecimal.ROUND_HALF_UP));
            inventory.setLastInTime(LocalDateTime.now());
            inventoryMapper.updateById(inventory);
        }
    }

    @Override
    public Page<PurchaseRecord> getPage(Integer pageNum, Integer pageSize) {
        Page<PurchaseRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<PurchaseRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(PurchaseRecord::getCreateTime);
        return page(page, wrapper);
    }
}