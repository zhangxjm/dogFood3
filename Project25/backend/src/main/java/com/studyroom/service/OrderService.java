package com.studyroom.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.studyroom.common.Result;
import com.studyroom.entity.Order;
import com.studyroom.entity.Reservation;
import com.studyroom.entity.User;
import com.studyroom.mapper.OrderMapper;
import com.studyroom.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderMapper orderMapper;
    private final UserMapper userMapper;

    @Transactional
    public void createOrder(Reservation reservation) {
        Order order = new Order();
        order.setReservationId(reservation.getId());
        order.setUserId(reservation.getUserId());
        order.setOrderNumber(generateOrderNumber());
        order.setTotalAmount(BigDecimal.ZERO);
        order.setStatus("PENDING");
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        
        orderMapper.insert(order);
    }

    @Transactional
    public void cancelOrderByReservationId(Long reservationId) {
        LambdaUpdateWrapper<Order> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Order::getReservationId, reservationId)
                    .set(Order::getStatus, "CANCELLED")
                    .set(Order::getUpdatedAt, LocalDateTime.now());
        orderMapper.update(null, updateWrapper);
    }

    public Result<List<Order>> getAllOrders() {
        List<Order> orders = orderMapper.selectAllWithDetails();
        return Result.success(orders);
    }

    public Result<List<Order>> getUserOrders(String username) {
        LambdaQueryWrapper<User> userQuery = new LambdaQueryWrapper<>();
        userQuery.eq(User::getUsername, username);
        User user = userMapper.selectOne(userQuery);
        
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        List<Order> orders = orderMapper.selectByUserIdWithDetails(user.getId());
        return Result.success(orders);
    }

    public Result<Order> getOrderById(Long id) {
        Order order = orderMapper.selectByIdWithDetails(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        return Result.success(order);
    }

    @Transactional
    public Result<Order> payOrder(Long id, String paymentMethod, String username) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        
        LambdaQueryWrapper<User> userQuery = new LambdaQueryWrapper<>();
        userQuery.eq(User::getUsername, username);
        User user = userMapper.selectOne(userQuery);
        
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        if (!user.getRole().equals("ADMIN") && !order.getUserId().equals(user.getId())) {
            return Result.error("无权操作该订单");
        }
        
        if (!order.getStatus().equals("PENDING")) {
            return Result.error("订单状态不允许支付");
        }
        
        order.setStatus("PAID");
        order.setPaymentMethod(paymentMethod);
        order.setPaidAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        
        orderMapper.updateById(order);
        
        return Result.success("支付成功", orderMapper.selectByIdWithDetails(id));
    }

    private String generateOrderNumber() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%04d", new Random().nextInt(10000));
        return "SR" + timestamp + random;
    }
}
