package com.coffeeshop.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.coffeeshop.dto.OrderDTO;
import com.coffeeshop.dto.OrderDetailDTO;
import com.coffeeshop.dto.OrderItemDTO;
import com.coffeeshop.entity.Member;
import com.coffeeshop.entity.Order;
import com.coffeeshop.entity.OrderItem;
import com.coffeeshop.mapper.OrderItemMapper;
import com.coffeeshop.mapper.OrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService extends ServiceImpl<OrderMapper, Order> {

    @Autowired
    private OrderItemMapper orderItemMapper;
    
    @Autowired
    private MemberService memberService;

    @Transactional(rollbackFor = Exception.class)
    public OrderDetailDTO createOrder(OrderDTO orderDTO) {
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setMemberId(orderDTO.getMemberId());
        order.setRemark(orderDTO.getRemark());
        order.setStatus(0);
        order.setCreateTime(LocalDateTime.now());
        order.setDeleted(0);

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (OrderItemDTO itemDTO : orderDTO.getItems()) {
            OrderItem item = new OrderItem();
            item.setProductId(itemDTO.getProductId());
            item.setProductName(itemDTO.getProductName());
            item.setProductImage(itemDTO.getProductImage());
            item.setPrice(itemDTO.getPrice());
            item.setQuantity(itemDTO.getQuantity());
            item.setAmount(itemDTO.getPrice().multiply(BigDecimal.valueOf(itemDTO.getQuantity())));
            item.setCreateTime(LocalDateTime.now());
            item.setDeleted(0);
            orderItems.add(item);
            totalAmount = totalAmount.add(item.getAmount());
        }

        order.setTotalAmount(totalAmount);

        BigDecimal discountAmount = BigDecimal.ZERO;
        BigDecimal vipDiscount = BigDecimal.ZERO;
        BigDecimal pointsDiscount = BigDecimal.ZERO;
        
        if (orderDTO.getMemberId() != null) {
            Member member = memberService.getById(orderDTO.getMemberId());
            if (member != null) {
                if (member.getLevel() >= 2) {
                    vipDiscount = totalAmount.multiply(BigDecimal.valueOf(0.1)).setScale(2, RoundingMode.HALF_UP);
                }

                if (orderDTO.getUsePoints() != null && orderDTO.getUsePoints() && member.getPoints().compareTo(BigDecimal.ZERO) > 0) {
                    pointsDiscount = member.getPoints().divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                }
            }
        }
        
        discountAmount = vipDiscount.add(pointsDiscount);
        
        if (discountAmount.compareTo(totalAmount) > 0) {
            discountAmount = totalAmount;
        }

        order.setDiscountAmount(discountAmount);
        order.setPayAmount(totalAmount.subtract(discountAmount).setScale(2, RoundingMode.HALF_UP));
        order.setUpdateTime(LocalDateTime.now());

        save(order);

        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
            orderItemMapper.insert(item);
        }

        OrderDetailDTO detailDTO = new OrderDetailDTO();
        detailDTO.setOrder(order);
        detailDTO.setItems(orderItems);

        if (orderDTO.getMemberId() != null) {
            Member member = memberService.getById(orderDTO.getMemberId());
            if (member != null) {
                detailDTO.setMemberName(member.getName());
                detailDTO.setMemberPhone(member.getPhone());
            }
        }

        return detailDTO;
    }

    @Transactional(rollbackFor = Exception.class)
    public OrderDetailDTO payOrder(Long orderId, String paymentMethod, BigDecimal receivedAmount) {
        Order order = getById(orderId);
        if (order == null || order.getStatus() != 0) {
            throw new RuntimeException("订单不存在或已支付");
        }

        order.setPaymentMethod(paymentMethod);
        order.setStatus(1);
        order.setPayTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        updateById(order);

        if (order.getMemberId() != null) {
            BigDecimal points = order.getPayAmount().setScale(0, RoundingMode.HALF_UP);
            memberService.addPoints(order.getMemberId(), points);
        }

        return getOrderDetail(orderId);
    }

    public OrderDetailDTO getOrderDetail(Long orderId) {
        Order order = getById(orderId);
        if (order == null) {
            return null;
        }

        LambdaQueryWrapper<OrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderItem::getOrderId, orderId)
               .eq(OrderItem::getDeleted, 0);
        List<OrderItem> items = orderItemMapper.selectList(wrapper);

        OrderDetailDTO detailDTO = new OrderDetailDTO();
        detailDTO.setOrder(order);
        detailDTO.setItems(items);

        if (order.getMemberId() != null) {
            Member member = memberService.getById(order.getMemberId());
            if (member != null) {
                detailDTO.setMemberName(member.getName());
                detailDTO.setMemberPhone(member.getPhone());
            }
        }

        return detailDTO;
    }

    public List<Order> getTodayOrders() {
        LocalDate today = LocalDate.now();
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay();

        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.between(Order::getCreateTime, start, end)
               .eq(Order::getDeleted, 0)
               .orderByDesc(Order::getCreateTime);
        return list(wrapper);
    }

    public List<Order> getOrdersByDate(LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();

        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.between(Order::getCreateTime, start, end)
               .eq(Order::getDeleted, 0)
               .orderByDesc(Order::getCreateTime);
        return list(wrapper);
    }

    public BigDecimal getTodaySales() {
        LocalDate today = LocalDate.now();
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay();

        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.between(Order::getPayTime, start, end)
               .eq(Order::getStatus, 1)
               .eq(Order::getDeleted, 0);

        List<Order> orders = list(wrapper);
        return orders.stream()
                .map(Order::getPayAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Long getTodayOrderCount() {
        LocalDate today = LocalDate.now();
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay();

        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.between(Order::getCreateTime, start, end)
               .eq(Order::getDeleted, 0);

        return count(wrapper);
    }

    private String generateOrderNo() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%04d", (int) (Math.random() * 10000));
        return "ORD" + date + random;
    }
}