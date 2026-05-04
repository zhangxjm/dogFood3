package com.tourism.ticket.service;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tourism.ticket.common.PageResult;
import com.tourism.ticket.common.Result;
import com.tourism.ticket.dto.CreateOrderDTO;
import com.tourism.ticket.dto.RefundDTO;
import com.tourism.ticket.entity.*;
import com.tourism.ticket.exception.BusinessException;
import com.tourism.ticket.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderMapper orderMapper;
    private final AttractionMapper attractionMapper;
    private final TicketTypeMapper ticketTypeMapper;
    private final LimitSettingMapper limitSettingMapper;
    private final DailyQuotaMapper dailyQuotaMapper;

    @Transactional
    public Result<Map<String, Object>> create(CreateOrderDTO dto, Long userId) {
        Attraction attraction = attractionMapper.selectById(dto.getAttractionId());
        if (attraction == null || attraction.getDeleted() == 1 || attraction.getStatus() != 1) {
            throw new BusinessException("景点不存在或已关闭");
        }

        TicketType ticketType = ticketTypeMapper.selectById(dto.getTicketTypeId());
        if (ticketType == null || ticketType.getDeleted() == 1 || ticketType.getStatus() != 1) {
            throw new BusinessException("门票类型不存在或已下架");
        }
        if (!ticketType.getAttractionId().equals(dto.getAttractionId())) {
            throw new BusinessException("门票类型与景点不匹配");
        }

        LimitSetting limitSetting = limitSettingMapper.selectOne(
                new LambdaQueryWrapper<LimitSetting>().eq(LimitSetting::getAttractionId, dto.getAttractionId())
        );
        if (limitSetting == null) {
            throw new BusinessException("景点限流配置不存在");
        }

        if (dto.getVisitDate().isBefore(LocalDate.now())) {
            throw new BusinessException("游玩日期不能早于今天");
        }

        LocalDate maxBookingDate = LocalDate.now().plusDays(limitSetting.getAdvanceBookingDays());
        if (dto.getVisitDate().isAfter(maxBookingDate)) {
            throw new BusinessException("最多只能提前" + limitSetting.getAdvanceBookingDays() + "天预约");
        }

        if (dto.getQuantity() < 1 || dto.getQuantity() > limitSetting.getMaxPerOrder()) {
            throw new BusinessException("单次最多购买" + limitSetting.getMaxPerOrder() + "张门票");
        }

        DailyQuota dailyQuota = dailyQuotaMapper.selectOne(
                new LambdaQueryWrapper<DailyQuota>()
                        .eq(DailyQuota::getAttractionId, dto.getAttractionId())
                        .eq(DailyQuota::getDate, dto.getVisitDate())
        );

        if (dailyQuota == null) {
            dailyQuota = new DailyQuota();
            dailyQuota.setAttractionId(dto.getAttractionId());
            dailyQuota.setDate(dto.getVisitDate());
            dailyQuota.setTotalQuota(limitSetting.getDailyQuota());
            dailyQuota.setUsedQuota(0);
            dailyQuota.setCreateTime(LocalDateTime.now());
            dailyQuota.setUpdateTime(LocalDateTime.now());
            dailyQuotaMapper.insert(dailyQuota);
        }

        if (dailyQuota.getUsedQuota() + dto.getQuantity() > dailyQuota.getTotalQuota()) {
            throw new BusinessException("该日期门票已售罄");
        }

        BigDecimal unitPrice = ticketType.getPrice();
        BigDecimal totalAmount = unitPrice.multiply(new BigDecimal(dto.getQuantity()));

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setAttractionId(dto.getAttractionId());
        order.setTicketTypeId(dto.getTicketTypeId());
        order.setVisitDate(dto.getVisitDate());
        order.setQuantity(dto.getQuantity());
        order.setUnitPrice(unitPrice);
        order.setTotalAmount(totalAmount);
        order.setVisitorName(dto.getVisitorName());
        order.setVisitorPhone(dto.getVisitorPhone());
        order.setVisitorIdCard(dto.getVisitorIdCard());
        order.setStatus(0);
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        order.setDeleted(0);
        orderMapper.insert(order);

        dailyQuota.setUsedQuota(dailyQuota.getUsedQuota() + dto.getQuantity());
        dailyQuota.setUpdateTime(LocalDateTime.now());
        dailyQuotaMapper.updateById(dailyQuota);

        Map<String, Object> result = new HashMap<>();
        result.put("orderId", order.getId());
        result.put("orderNo", order.getOrderNo());
        result.put("totalAmount", totalAmount);
        
        return Result.success(result);
    }

    @Transactional
    public Result<?> pay(Long orderId, Long userId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || order.getDeleted() == 1) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此订单");
        }
        if (order.getStatus() != 0) {
            throw new BusinessException("订单状态异常，无法支付");
        }

        order.setStatus(1);
        order.setPayTime(LocalDateTime.now());
        order.setVoucherCode(generateVoucherCode());
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);

        return Result.success();
    }

    public Result<Order> detail(Long orderId, Long userId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || order.getDeleted() == 1) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("无权查看此订单");
        }
        return Result.success(order);
    }

    public Result<PageResult<Order>> myOrders(Long current, Long size, Integer status, Long userId) {
        Page<Order> page = new Page<>(current, size);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .eq(status != null, Order::getStatus, status)
                .eq(Order::getDeleted, 0)
                .orderByDesc(Order::getCreateTime);
        
        Page<Order> result = orderMapper.selectPage(page, wrapper);
        
        PageResult<Order> pageResult = new PageResult<>();
        pageResult.setRecords(result.getRecords());
        pageResult.setTotal(result.getTotal());
        pageResult.setSize(result.getSize());
        pageResult.setCurrent(result.getCurrent());
        pageResult.setPages(result.getPages());
        
        return Result.success(pageResult);
    }

    public Result<PageResult<Order>> adminPage(Long current, Long size, Integer status, String orderNo) {
        Page<Order> page = new Page<>(current, size);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(status != null, Order::getStatus, status)
                .like(orderNo != null && !orderNo.isEmpty(), Order::getOrderNo, orderNo)
                .eq(Order::getDeleted, 0)
                .orderByDesc(Order::getCreateTime);
        
        Page<Order> result = orderMapper.selectPage(page, wrapper);
        
        PageResult<Order> pageResult = new PageResult<>();
        pageResult.setRecords(result.getRecords());
        pageResult.setTotal(result.getTotal());
        pageResult.setSize(result.getSize());
        pageResult.setCurrent(result.getCurrent());
        pageResult.setPages(result.getPages());
        
        return Result.success(pageResult);
    }

    @Transactional
    public Result<?> applyRefund(Long orderId, RefundDTO dto, Long userId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || order.getDeleted() == 1) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此订单");
        }
        if (order.getStatus() != 1) {
            throw new BusinessException("只有已支付的订单才能申请退票");
        }

        LimitSetting limitSetting = limitSettingMapper.selectOne(
                new LambdaQueryWrapper<LimitSetting>().eq(LimitSetting::getAttractionId, order.getAttractionId())
        );

        if (limitSetting != null) {
            LocalDateTime cancelDeadline = order.getVisitDate().atStartOfDay()
                    .minusHours(limitSetting.getCancelHours());
            if (LocalDateTime.now().isAfter(cancelDeadline)) {
                throw new BusinessException("已过退票截止时间，无法退票");
            }
        }

        order.setRefundReason(dto.getRefundReason());
        order.setStatus(4);
        order.setRefundTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);

        DailyQuota dailyQuota = dailyQuotaMapper.selectOne(
                new LambdaQueryWrapper<DailyQuota>()
                        .eq(DailyQuota::getAttractionId, order.getAttractionId())
                        .eq(DailyQuota::getDate, order.getVisitDate())
        );
        if (dailyQuota != null && dailyQuota.getUsedQuota() >= order.getQuantity()) {
            dailyQuota.setUsedQuota(dailyQuota.getUsedQuota() - order.getQuantity());
            dailyQuota.setUpdateTime(LocalDateTime.now());
            dailyQuotaMapper.updateById(dailyQuota);
        }

        return Result.success();
    }

    @Transactional
    public Result<?> verify(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || order.getDeleted() == 1) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() != 1) {
            throw new BusinessException("只有已支付的订单才能核放入园");
        }

        order.setStatus(2);
        order.setEnterTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);

        return Result.success();
    }

    @Transactional
    public Result<?> cancel(Long orderId, Long userId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || order.getDeleted() == 1) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此订单");
        }
        if (order.getStatus() != 0) {
            throw new BusinessException("只有待支付的订单才能取消");
        }

        order.setStatus(3);
        order.setCancelTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);

        DailyQuota dailyQuota = dailyQuotaMapper.selectOne(
                new LambdaQueryWrapper<DailyQuota>()
                        .eq(DailyQuota::getAttractionId, order.getAttractionId())
                        .eq(DailyQuota::getDate, order.getVisitDate())
        );
        if (dailyQuota != null && dailyQuota.getUsedQuota() >= order.getQuantity()) {
            dailyQuota.setUsedQuota(dailyQuota.getUsedQuota() - order.getQuantity());
            dailyQuota.setUpdateTime(LocalDateTime.now());
            dailyQuotaMapper.updateById(dailyQuota);
        }

        return Result.success();
    }

    public Result<Map<String, Object>> statistics() {
        Map<String, Object> result = new HashMap<>();
        
        Long totalOrders = orderMapper.selectCount(
                new LambdaQueryWrapper<Order>().eq(Order::getDeleted, 0)
        );
        result.put("totalOrders", totalOrders);
        
        Long paidOrders = orderMapper.selectCount(
                new LambdaQueryWrapper<Order>().eq(Order::getDeleted, 0).eq(Order::getStatus, 1)
        );
        result.put("paidOrders", paidOrders);
        
        Long todayOrders = orderMapper.selectCount(
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getDeleted, 0)
                        .ge(Order::getCreateTime, LocalDate.now().atStartOfDay())
        );
        result.put("todayOrders", todayOrders);
        
        return Result.success(result);
    }

    private String generateOrderNo() {
        return "ORD" + System.currentTimeMillis() + RandomUtil.randomNumbers(4);
    }

    private String generateVoucherCode() {
        return RandomUtil.randomNumbers(8);
    }
}