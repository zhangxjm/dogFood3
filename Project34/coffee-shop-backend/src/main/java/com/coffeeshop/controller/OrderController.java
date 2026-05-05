package com.coffeeshop.controller;

import com.coffeeshop.config.Result;
import com.coffeeshop.dto.OrderDTO;
import com.coffeeshop.dto.OrderDetailDTO;
import com.coffeeshop.entity.Order;
import com.coffeeshop.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping("/create")
    public Result<OrderDetailDTO> createOrder(@RequestBody OrderDTO orderDTO) {
        OrderDetailDTO orderDetail = orderService.createOrder(orderDTO);
        return Result.success(orderDetail);
    }

    @PostMapping("/pay/{orderId}")
    public Result<OrderDetailDTO> payOrder(
            @PathVariable Long orderId,
            @RequestParam String paymentMethod,
            @RequestParam(required = false) BigDecimal receivedAmount) {
        if (receivedAmount == null) {
            receivedAmount = BigDecimal.ZERO;
        }
        OrderDetailDTO orderDetail = orderService.payOrder(orderId, paymentMethod, receivedAmount);
        return Result.success(orderDetail);
    }

    @GetMapping("/{id}")
    public Result<OrderDetailDTO> getOrderDetail(@PathVariable Long id) {
        OrderDetailDTO orderDetail = orderService.getOrderDetail(id);
        return Result.success(orderDetail);
    }

    @GetMapping("/today")
    public Result<List<Order>> getTodayOrders() {
        List<Order> orders = orderService.getTodayOrders();
        return Result.success(orders);
    }

    @GetMapping("/date/{date}")
    public Result<List<Order>> getOrdersByDate(@PathVariable String date) {
        LocalDate localDate = LocalDate.parse(date);
        List<Order> orders = orderService.getOrdersByDate(localDate);
        return Result.success(orders);
    }

    @GetMapping("/statistics/today")
    public Result<Map<String, Object>> getTodayStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("todaySales", orderService.getTodaySales());
        statistics.put("todayOrderCount", orderService.getTodayOrderCount());
        return Result.success(statistics);
    }

    @PostMapping("/print/{orderId}")
    public Result<String> printReceipt(@PathVariable Long orderId) {
        OrderDetailDTO orderDetail = orderService.getOrderDetail(orderId);
        if (orderDetail == null) {
            return Result.error("订单不存在");
        }
        return Result.success("打印成功");
    }
}