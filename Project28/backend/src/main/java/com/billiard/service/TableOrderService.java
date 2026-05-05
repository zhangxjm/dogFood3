package com.billiard.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.billiard.dto.OrderSettlementDTO;
import com.billiard.dto.TableOrderDTO;
import com.billiard.entity.TableOrder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

public interface TableOrderService extends IService<TableOrder> {
    
    TableOrder createOrder(TableOrderDTO dto, Long operatorId);
    
    TableOrder settlementOrder(OrderSettlementDTO dto, Long operatorId);
    
    TableOrder getActiveOrderByTableId(Long tableId);
    
    Page<TableOrder> pageOrder(Integer current, Integer size, String orderNo, Long tableId, 
                                 Integer status, LocalDateTime startTime, LocalDateTime endTime);
    
    Map<String, Object> calculateCost(Long tableId, LocalDateTime startTime, Long memberId);
    
    BigDecimal calculateAmount(BigDecimal hourlyRate, long durationMinutes);
    
    TableOrder getOrderDetail(Long orderId);
}
