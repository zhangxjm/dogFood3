package com.office.supply.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.office.supply.entity.Requisition;
import com.office.supply.entity.RequisitionItem;
import java.util.List;

public interface RequisitionService extends IService<Requisition> {
    
    String generateRequisitionNo();
    
    void createRequisition(Requisition requisition, List<RequisitionItem> items);
    
    void approve(Long id, Boolean approved, String remark, Long approverId);
    
    void receive(Long id);
    
    Page<Requisition> getMyRequisitions(Long userId, Integer pageNum, Integer pageSize);
    
    Page<Requisition> getPendingApprovals(Integer pageNum, Integer pageSize);
    
    List<RequisitionItem> getItemsByRequisitionId(Long requisitionId);
}