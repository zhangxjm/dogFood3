package com.billiard.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.billiard.common.Result;
import com.billiard.dto.OrderSettlementDTO;
import com.billiard.dto.TableOrderDTO;
import com.billiard.entity.TableOrder;
import com.billiard.service.TableOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class TableOrderController {

    private final TableOrderService tableOrderService;

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getDetails() instanceof Long) {
            return (Long) auth.getDetails();
        }
        return 1L;
    }

    @GetMapping
    public Result<Page<TableOrder>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Long tableId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) LocalDateTime startTime,
            @RequestParam(required = false) LocalDateTime endTime) {
        Page<TableOrder> page = tableOrderService.pageOrder(current, size, orderNo, tableId, status, startTime, endTime);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<TableOrder> getById(@PathVariable Long id) {
        TableOrder order = tableOrderService.getOrderDetail(id);
        return Result.success(order);
    }

    @GetMapping("/active/{tableId}")
    public Result<TableOrder> getActiveByTableId(@PathVariable Long tableId) {
        TableOrder order = tableOrderService.getActiveOrderByTableId(tableId);
        return Result.success(order);
    }

    @PostMapping("/calculate")
    public Result<Map<String, Object>> calculateCost(@RequestBody Map<String, Object> params) {
        Long tableId = Long.valueOf(params.get("tableId").toString());
        LocalDateTime startTime = LocalDateTime.parse(params.get("startTime").toString());
        Long memberId = params.get("memberId") != null ? Long.valueOf(params.get("memberId").toString()) : null;
        
        Map<String, Object> result = tableOrderService.calculateCost(tableId, startTime, memberId);
        return Result.success(result);
    }

    @PostMapping("/open")
    public Result<TableOrder> openTable(@Valid @RequestBody TableOrderDTO dto) {
        Long operatorId = getCurrentUserId();
        TableOrder order = tableOrderService.createOrder(dto, operatorId);
        return Result.success(order);
    }

    @PostMapping("/settlement")
    public Result<TableOrder> settlement(@Valid @RequestBody OrderSettlementDTO dto) {
        Long operatorId = getCurrentUserId();
        TableOrder order = tableOrderService.settlementOrder(dto, operatorId);
        return Result.success(order);
    }
}
