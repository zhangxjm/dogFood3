package com.tourism.ticket.controller;

import com.tourism.ticket.common.PageResult;
import com.tourism.ticket.common.Result;
import com.tourism.ticket.dto.CreateOrderDTO;
import com.tourism.ticket.dto.RefundDTO;
import com.tourism.ticket.entity.Order;
import com.tourism.ticket.security.JwtUtils;
import com.tourism.ticket.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final JwtUtils jwtUtils;

    @PostMapping("/create")
    public Result<Map<String, Object>> create(@Valid @RequestBody CreateOrderDTO dto, HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        return orderService.create(dto, userId);
    }

    @PostMapping("/pay/{orderId}")
    public Result<?> pay(@PathVariable Long orderId, HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        return orderService.pay(orderId, userId);
    }

    @GetMapping("/detail/{orderId}")
    public Result<Order> detail(@PathVariable Long orderId, HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        return orderService.detail(orderId, userId);
    }

    @GetMapping("/my-orders")
    public Result<PageResult<Order>> myOrders(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        return orderService.myOrders(current, size, status, userId);
    }

    @PostMapping("/refund/{orderId}")
    public Result<?> applyRefund(@PathVariable Long orderId, @RequestBody(required = false) RefundDTO dto, HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        if (dto == null) {
            dto = new RefundDTO();
        }
        return orderService.applyRefund(orderId, dto, userId);
    }

    @PostMapping("/cancel/{orderId}")
    public Result<?> cancel(@PathVariable Long orderId, HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        return orderService.cancel(orderId, userId);
    }

    @GetMapping("/page")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<PageResult<Order>> adminPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String orderNo) {
        return orderService.adminPage(current, size, status, orderNo);
    }

    @PostMapping("/verify/{orderId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> verify(@PathVariable Long orderId) {
        return orderService.verify(orderId);
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Map<String, Object>> statistics() {
        return orderService.statistics();
    }

    private Long getUserIdFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            String jwt = bearerToken.substring(7);
            return jwtUtils.getUserIdFromToken(jwt);
        }
        return null;
    }
}