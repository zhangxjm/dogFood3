package com.coffeeshop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.coffeeshop.config.Result;
import com.coffeeshop.entity.Order;
import com.coffeeshop.entity.OrderItem;
import com.coffeeshop.mapper.OrderItemMapper;
import com.coffeeshop.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Autowired
    private OrderService orderService;
    
    @Autowired
    private OrderItemMapper orderItemMapper;

    @GetMapping("/today")
    public Result<Map<String, Object>> getTodayStatistics() {
        Map<String, Object> result = new HashMap<>();
        
        LocalDate today = LocalDate.now();
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay();
        
        LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
        orderWrapper.between(Order::getPayTime, start, end)
                   .eq(Order::getStatus, 1)
                   .eq(Order::getDeleted, 0);
        List<Order> paidOrders = orderService.list(orderWrapper);
        
        BigDecimal totalSales = paidOrders.stream()
                .map(Order::getPayAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        LambdaQueryWrapper<Order> allOrderWrapper = new LambdaQueryWrapper<>();
        allOrderWrapper.between(Order::getCreateTime, start, end)
                      .eq(Order::getDeleted, 0);
        Long orderCount = orderService.count(allOrderWrapper);
        
        Long memberOrderCount = paidOrders.stream()
                .filter(o -> o.getMemberId() != null)
                .count();
        
        result.put("totalSales", totalSales);
        result.put("orderCount", orderCount);
        result.put("memberOrderCount", memberOrderCount);
        result.put("cashOrderCount", paidOrders.size() - memberOrderCount);
        
        return Result.success(result);
    }

    @GetMapping("/range")
    public Result<Map<String, Object>> getRangeStatistics(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        
        Map<String, Object> result = new HashMap<>();
        
        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate).plusDays(1);
        
        LocalDateTime startDateTime = start.atStartOfDay();
        LocalDateTime endDateTime = end.atStartOfDay();
        
        LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
        orderWrapper.between(Order::getPayTime, startDateTime, endDateTime)
                   .eq(Order::getStatus, 1)
                   .eq(Order::getDeleted, 0);
        List<Order> paidOrders = orderService.list(orderWrapper);
        
        BigDecimal totalSales = paidOrders.stream()
                .map(Order::getPayAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        LambdaQueryWrapper<Order> allOrderWrapper = new LambdaQueryWrapper<>();
        allOrderWrapper.between(Order::getCreateTime, startDateTime, endDateTime)
                      .eq(Order::getDeleted, 0);
        Long orderCount = orderService.count(allOrderWrapper);
        
        Map<String, BigDecimal> dailySales = new LinkedHashMap<>();
        for (LocalDate date = start; date.isBefore(end); date = date.plusDays(1)) {
            final LocalDate currentDate = date;
            LocalDateTime dayStart = currentDate.atStartOfDay();
            LocalDateTime dayEnd = currentDate.plusDays(1).atStartOfDay();
            
            BigDecimal daySales = paidOrders.stream()
                    .filter(o -> o.getPayTime() != null && 
                            o.getPayTime().isAfter(dayStart) && 
                            o.getPayTime().isBefore(dayEnd))
                    .map(Order::getPayAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            dailySales.put(currentDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")), daySales);
        }
        
        result.put("totalSales", totalSales);
        result.put("orderCount", orderCount);
        result.put("dailySales", dailySales);
        
        return Result.success(result);
    }

    @GetMapping("/products")
    public Result<List<Map<String, Object>>> getProductStatistics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        
        LocalDateTime start;
        LocalDateTime end;
        
        if (startDate != null && endDate != null) {
            start = LocalDate.parse(startDate).atStartOfDay();
            end = LocalDate.parse(endDate).plusDays(1).atStartOfDay();
        } else {
            LocalDate today = LocalDate.now();
            start = today.atStartOfDay();
            end = today.plusDays(1).atStartOfDay();
        }
        
        LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
        orderWrapper.between(Order::getPayTime, start, end)
                   .eq(Order::getStatus, 1)
                   .eq(Order::getDeleted, 0);
        List<Order> paidOrders = orderService.list(orderWrapper);
        
        List<Long> orderIds = paidOrders.stream()
                .map(Order::getId)
                .collect(Collectors.toList());
        
        List<Map<String, Object>> result = new ArrayList<>();
        
        if (!orderIds.isEmpty()) {
            LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
            itemWrapper.in(OrderItem::getOrderId, orderIds)
                      .eq(OrderItem::getDeleted, 0);
            List<OrderItem> orderItems = orderItemMapper.selectList(itemWrapper);
            
            Map<String, List<OrderItem>> productMap = orderItems.stream()
                    .collect(Collectors.groupingBy(OrderItem::getProductName));
            
            for (Map.Entry<String, List<OrderItem>> entry : productMap.entrySet()) {
                Map<String, Object> productStat = new HashMap<>();
                productStat.put("productName", entry.getKey());
                
                int totalQuantity = entry.getValue().stream()
                        .mapToInt(OrderItem::getQuantity)
                        .sum();
                
                BigDecimal totalAmount = entry.getValue().stream()
                        .map(OrderItem::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                
                productStat.put("quantity", totalQuantity);
                productStat.put("amount", totalAmount);
                result.add(productStat);
            }
            
            result.sort((a, b) -> ((BigDecimal) b.get("amount")).compareTo((BigDecimal) a.get("amount")));
        }
        
        return Result.success(result);
    }
}