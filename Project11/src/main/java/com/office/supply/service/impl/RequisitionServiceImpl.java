package com.office.supply.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.office.supply.entity.Inventory;
import com.office.supply.entity.Requisition;
import com.office.supply.entity.RequisitionItem;
import com.office.supply.mapper.InventoryMapper;
import com.office.supply.mapper.RequisitionItemMapper;
import com.office.supply.mapper.RequisitionMapper;
import com.office.supply.service.RequisitionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RequisitionServiceImpl extends ServiceImpl<RequisitionMapper, Requisition> implements RequisitionService {

    private final RequisitionMapper requisitionMapper;
    private final RequisitionItemMapper requisitionItemMapper;
    private final InventoryMapper inventoryMapper;

    @Override
    public String generateRequisitionNo() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String timestamp = LocalDateTime.now().format(formatter);
        String uuid = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        return "RQ" + timestamp + uuid;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createRequisition(Requisition requisition, List<RequisitionItem> items) {
        requisition.setRequisitionNo(generateRequisitionNo());
        requisition.setStatus(0);
        requisition.setApplyTime(LocalDateTime.now());
        
        int totalQuantity = items.stream().mapToInt(RequisitionItem::getQuantity).sum();
        requisition.setTotalQuantity(totalQuantity);
        
        save(requisition);
        
        for (RequisitionItem item : items) {
            item.setRequisitionId(requisition.getId());
            item.setApprovedQuantity(0);
            item.setReceiveQuantity(0);
            requisitionItemMapper.insert(item);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long id, Boolean approved, String remark, Long approverId) {
        Requisition requisition = getById(id);
        if (requisition == null || requisition.getStatus() != 0) {
            throw new RuntimeException("申领单状态不正确");
        }
        
        requisition.setStatus(approved ? 1 : 2);
        requisition.setApproveTime(LocalDateTime.now());
        requisition.setApproveBy(approverId);
        requisition.setApproveRemark(remark);
        updateById(requisition);
        
        if (approved) {
            List<RequisitionItem> items = getItemsByRequisitionId(id);
            for (RequisitionItem item : items) {
                item.setApprovedQuantity(item.getQuantity());
                requisitionItemMapper.updateById(item);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void receive(Long id) {
        Requisition requisition = getById(id);
        if (requisition == null || requisition.getStatus() != 1) {
            throw new RuntimeException("申领单状态不正确，无法领用");
        }
        
        List<RequisitionItem> items = getItemsByRequisitionId(id);
        
        for (RequisitionItem item : items) {
            Inventory inventory = inventoryMapper.selectOne(
                new LambdaQueryWrapper<Inventory>().eq(Inventory::getSupplyId, item.getSupplyId())
            );
            
            if (inventory == null || inventory.getQuantity() < item.getApprovedQuantity()) {
                throw new RuntimeException("库存不足，无法领用");
            }
            
            inventory.setQuantity(inventory.getQuantity() - item.getApprovedQuantity());
            inventory.setTotalValue(inventory.getUnitPrice().multiply(
                java.math.BigDecimal.valueOf(inventory.getQuantity())
            ));
            inventory.setLastOutTime(LocalDateTime.now());
            inventoryMapper.updateById(inventory);
            
            item.setReceiveQuantity(item.getApprovedQuantity());
            requisitionItemMapper.updateById(item);
        }
        
        requisition.setStatus(3);
        requisition.setReceiveTime(LocalDateTime.now());
        updateById(requisition);
    }

    @Override
    public Page<Requisition> getMyRequisitions(Long userId, Integer pageNum, Integer pageSize) {
        Page<Requisition> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Requisition> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Requisition::getUserId, userId)
               .orderByDesc(Requisition::getCreateTime);
        return page(page, wrapper);
    }

    @Override
    public Page<Requisition> getPendingApprovals(Integer pageNum, Integer pageSize) {
        Page<Requisition> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Requisition> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Requisition::getStatus, 0)
               .orderByAsc(Requisition::getCreateTime);
        return page(page, wrapper);
    }

    @Override
    public List<RequisitionItem> getItemsByRequisitionId(Long requisitionId) {
        LambdaQueryWrapper<RequisitionItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RequisitionItem::getRequisitionId, requisitionId);
        return requisitionItemMapper.selectList(wrapper);
    }
}