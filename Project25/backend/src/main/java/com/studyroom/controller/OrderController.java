package com.studyroom.controller;

import com.studyroom.common.Result;
import com.studyroom.entity.Order;
import com.studyroom.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping
    public Result<List<Order>> getAllOrders() {
        return orderService.getAllOrders();
    }

    @GetMapping("/my")
    public Result<List<Order>> getUserOrders(
            @AuthenticationPrincipal String username) {
        return orderService.getUserOrders(username);
    }

    @GetMapping("/{id}")
    public Result<Order> getOrderById(@PathVariable Long id) {
        return orderService.getOrderById(id);
    }

    @PutMapping("/{id}/pay")
    public Result<Order> payOrder(
            @PathVariable Long id,
            @RequestParam String paymentMethod,
            @AuthenticationPrincipal String username) {
        return orderService.payOrder(id, paymentMethod, username);
    }
}
