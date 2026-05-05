package com.billiard.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.billiard.dto.OrderSettlementDTO;
import com.billiard.dto.TableOrderDTO;
import com.billiard.entity.*;
import com.billiard.mapper.*;
import com.billiard.service.TableOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class TableOrderServiceImpl extends ServiceImpl<TableOrderMapper, TableOrder> implements TableOrderService {

    private final TableMapper tableMapper;
    private final MemberMapper memberMapper;
    private final ConsumeRecordMapper consumeRecordMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TableOrder createOrder(TableOrderDTO dto, Long operatorId) {
        Table table = tableMapper.selectById(dto.getTableId());
        if (table == null) {
            throw new IllegalArgumentException("球桌不存在");
        }
        if (table.getStatus() == 1) {
            throw new IllegalArgumentException("球桌已被占用");
        }

        TableOrder exist = getActiveOrderByTableId(dto.getTableId());
        if (exist != null) {
            throw new IllegalArgumentException("球桌已有进行中的订单");
        }

        Member member = null;
        if (dto.getMemberId() != null) {
            member = memberMapper.selectById(dto.getMemberId());
        } else if (StringUtils.hasText(dto.getMemberPhone())) {
            member = memberMapper.selectOne(new LambdaQueryWrapper<Member>()
                    .eq(Member::getPhone, dto.getMemberPhone()));
        }

        TableOrder order = new TableOrder();
        order.setOrderNo("ORD" + IdUtil.getSnowflakeNextIdStr());
        order.setTableId(dto.getTableId());
        order.setMemberId(member != null ? member.getId() : null);
        order.setStartTime(LocalDateTime.now());
        order.setHourlyRate(table.getHourlyRate());
        order.setStatus(0);
        order.setOperatorId(operatorId);
        order.setRemark(dto.getRemark());

        this.save(order);

        table.setStatus(1);
        tableMapper.updateById(table);

        log.info("球桌 {} 开台成功，订单号: {}", table.getTableNo(), order.getOrderNo());
        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TableOrder settlementOrder(OrderSettlementDTO dto, Long operatorId) {
        TableOrder order = this.getById(dto.getOrderId());
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (order.getStatus() == 1) {
            throw new IllegalArgumentException("订单已结算");
        }

        Table table = tableMapper.selectById(order.getTableId());
        if (table == null) {
            throw new IllegalArgumentException("球桌不存在");
        }

        LocalDateTime endTime = LocalDateTime.now();
        long durationMinutes = Duration.between(order.getStartTime(), endTime).toMinutes();
        if (durationMinutes < 1) {
            durationMinutes = 1;
        }

        BigDecimal totalAmount = calculateAmount(order.getHourlyRate(), durationMinutes);
        BigDecimal actualAmount = totalAmount;
        BigDecimal discountAmount = BigDecimal.ZERO;

        Member member = null;
        if (order.getMemberId() != null) {
            member = memberMapper.selectById(order.getMemberId());
        } else if (dto.getMemberId() != null) {
            member = memberMapper.selectById(dto.getMemberId());
        }

        if (member != null) {
            if (member.getBalance().compareTo(actualAmount) < 0) {
                throw new IllegalArgumentException("会员余额不足");
            }
            member.setBalance(member.getBalance().subtract(actualAmount));
            member.setTotalConsumeCount(member.getTotalConsumeCount() + 1);
            member.setTotalConsumeAmount(member.getTotalConsumeAmount().add(actualAmount));
            memberMapper.updateById(member);
        }

        order.setEndTime(endTime);
        order.setDuration(durationMinutes);
        order.setTotalAmount(totalAmount);
        order.setDiscountAmount(discountAmount);
        order.setActualAmount(actualAmount);
        order.setPaymentMethod(StringUtils.hasText(dto.getPaymentMethod()) ? dto.getPaymentMethod() : "CASH");
        order.setStatus(1);
        order.setOperatorId(operatorId);

        this.updateById(order);

        table.setStatus(0);
        tableMapper.updateById(table);

        ConsumeRecord record = new ConsumeRecord();
        record.setRecordNo("REC" + IdUtil.getSnowflakeNextIdStr());
        record.setOrderId(order.getId());
        record.setMemberId(order.getMemberId());
        record.setTableId(order.getTableId());
        record.setConsumeType("TABLE");
        record.setStartTime(order.getStartTime());
        record.setEndTime(endTime);
        record.setDuration(durationMinutes);
        record.setUnitPrice(order.getHourlyRate());
        record.setAmount(totalAmount);
        record.setDiscount(discountAmount);
        record.setActualAmount(actualAmount);
        record.setPaymentMethod(order.getPaymentMethod());
        record.setOperatorId(operatorId);
        consumeRecordMapper.insert(record);

        log.info("订单 {} 结算成功，金额: {} 元", order.getOrderNo(), actualAmount);
        return order;
    }

    @Override
    public TableOrder getActiveOrderByTableId(Long tableId) {
        return this.getOne(new LambdaQueryWrapper<TableOrder>()
                .eq(TableOrder::getTableId, tableId)
                .eq(TableOrder::getStatus, 0)
                .orderByDesc(TableOrder::getCreateTime)
                .last("LIMIT 1"));
    }

    @Override
    public Page<TableOrder> pageOrder(Integer current, Integer size, String orderNo, Long tableId,
                                       Integer status, LocalDateTime startTime, LocalDateTime endTime) {
        Page<TableOrder> page = new Page<>(current, size);
        LambdaQueryWrapper<TableOrder> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(orderNo)) {
            wrapper.like(TableOrder::getOrderNo, orderNo);
        }
        if (tableId != null) {
            wrapper.eq(TableOrder::getTableId, tableId);
        }
        if (status != null) {
            wrapper.eq(TableOrder::getStatus, status);
        }
        if (startTime != null) {
            wrapper.ge(TableOrder::getCreateTime, startTime);
        }
        if (endTime != null) {
            wrapper.le(TableOrder::getCreateTime, endTime);
        }
        wrapper.orderByDesc(TableOrder::getCreateTime);

        return this.page(page, wrapper);
    }

    @Override
    public Map<String, Object> calculateCost(Long tableId, LocalDateTime startTime, Long memberId) {
        Table table = tableMapper.selectById(tableId);
        if (table == null) {
            throw new IllegalArgumentException("球桌不存在");
        }

        LocalDateTime now = LocalDateTime.now();
        long durationMinutes = Duration.between(startTime, now).toMinutes();
        if (durationMinutes < 1) {
            durationMinutes = 1;
        }

        BigDecimal totalAmount = calculateAmount(table.getHourlyRate(), durationMinutes);
        BigDecimal discountAmount = BigDecimal.ZERO;
        BigDecimal actualAmount = totalAmount;

        Member member = null;
        if (memberId != null) {
            member = memberMapper.selectById(memberId);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("tableId", tableId);
        result.put("tableNo", table.getTableNo());
        result.put("hourlyRate", table.getHourlyRate());
        result.put("startTime", startTime);
        result.put("currentTime", now);
        result.put("durationMinutes", durationMinutes);
        result.put("hours", String.format("%.2f", durationMinutes / 60.0));
        result.put("totalAmount", totalAmount);
        result.put("discountAmount", discountAmount);
        result.put("actualAmount", actualAmount);

        if (member != null) {
            result.put("member", Map.of(
                    "id", member.getId(),
                    "name", member.getName(),
                    "phone", member.getPhone(),
                    "balance", member.getBalance()
            ));
        }

        return result;
    }

    @Override
    public BigDecimal calculateAmount(BigDecimal hourlyRate, long durationMinutes) {
        if (durationMinutes <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal minutes = BigDecimal.valueOf(durationMinutes);
        BigDecimal hours = minutes.divide(BigDecimal.valueOf(60), 4, RoundingMode.HALF_UP);
        return hourlyRate.multiply(hours).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public TableOrder getOrderDetail(Long orderId) {
        return this.getById(orderId);
    }
}
