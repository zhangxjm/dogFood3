package com.billiard.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.billiard.entity.*;
import com.billiard.mapper.*;
import com.billiard.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final TableOrderMapper tableOrderMapper;
    private final TableMapper tableMapper;
    private final MemberMapper memberMapper;
    private final MemberRechargeMapper memberRechargeMapper;
    private final ConsumeRecordMapper consumeRecordMapper;

    @Override
    public Map<String, Object> getTodayStatistics() {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.plusDays(1).atStartOfDay();

        return calculateStatistics(startOfDay, endOfDay);
    }

    @Override
    public Map<String, Object> getDateRangeStatistics(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.plusDays(1).atStartOfDay();

        return calculateStatistics(start, end);
    }

    private Map<String, Object> calculateStatistics(LocalDateTime start, LocalDateTime end) {
        Map<String, Object> result = new HashMap<>();

        Long orderCount = tableOrderMapper.selectCount(new LambdaQueryWrapper<TableOrder>()
                .eq(TableOrder::getStatus, 1)
                .ge(TableOrder::getCreateTime, start)
                .lt(TableOrder::getCreateTime, end));
        result.put("orderCount", orderCount);

        List<TableOrder> orders = tableOrderMapper.selectList(new LambdaQueryWrapper<TableOrder>()
                .eq(TableOrder::getStatus, 1)
                .ge(TableOrder::getCreateTime, start)
                .lt(TableOrder::getCreateTime, end));
        BigDecimal totalRevenue = orders.stream()
                .map(TableOrder::getActualAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.put("totalRevenue", totalRevenue);

        Long activeOrderCount = tableOrderMapper.selectCount(new LambdaQueryWrapper<TableOrder>()
                .eq(TableOrder::getStatus, 0));
        result.put("activeOrderCount", activeOrderCount);

        Long totalTableCount = tableMapper.selectCount(new LambdaQueryWrapper<Table>()
                .eq(Table::getDeleted, 0));
        result.put("totalTableCount", totalTableCount);

        Long availableTableCount = tableMapper.selectCount(new LambdaQueryWrapper<Table>()
                .eq(Table::getStatus, 0)
                .eq(Table::getDeleted, 0));
        result.put("availableTableCount", availableTableCount);

        Long totalMemberCount = memberMapper.selectCount(new LambdaQueryWrapper<Member>()
                .eq(Member::getDeleted, 0));
        result.put("totalMemberCount", totalMemberCount);

        Long newMemberCount = memberMapper.selectCount(new LambdaQueryWrapper<Member>()
                .ge(Member::getCreateTime, start)
                .lt(Member::getCreateTime, end)
                .eq(Member::getDeleted, 0));
        result.put("newMemberCount", newMemberCount);

        List<MemberRecharge> recharges = memberRechargeMapper.selectList(new LambdaQueryWrapper<MemberRecharge>()
                .ge(MemberRecharge::getCreateTime, start)
                .lt(MemberRecharge::getCreateTime, end));
        BigDecimal totalRecharge = recharges.stream()
                .map(MemberRecharge::getRechargeAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.put("totalRecharge", totalRecharge);

        return result;
    }

    @Override
    public Map<String, Object> getDashboardStatistics() {
        Map<String, Object> result = new HashMap<>();

        Map<String, Object> today = getTodayStatistics();
        result.put("today", today);

        LocalDate todayDate = LocalDate.now();
        LocalDate weekStart = todayDate.with(DayOfWeek.MONDAY);
        Map<String, Object> thisWeek = getDateRangeStatistics(weekStart, todayDate);
        result.put("thisWeek", thisWeek);

        LocalDate monthStart = todayDate.withDayOfMonth(1);
        Map<String, Object> thisMonth = getDateRangeStatistics(monthStart, todayDate);
        result.put("thisMonth", thisMonth);

        List<Map<String, Object>> recentOrders = new ArrayList<>();
        List<TableOrder> orders = tableOrderMapper.selectList(new LambdaQueryWrapper<TableOrder>()
                .orderByDesc(TableOrder::getCreateTime)
                .last("LIMIT 10"));
        for (TableOrder order : orders) {
            Map<String, Object> orderMap = new HashMap<>();
            orderMap.put("orderNo", order.getOrderNo());
            orderMap.put("tableId", order.getTableId());
            orderMap.put("startTime", order.getStartTime());
            orderMap.put("endTime", order.getEndTime());
            orderMap.put("actualAmount", order.getActualAmount());
            orderMap.put("status", order.getStatus());
            recentOrders.add(orderMap);
        }
        result.put("recentOrders", recentOrders);

        List<Map<String, Object>> activeOrders = new ArrayList<>();
        List<TableOrder> activeList = tableOrderMapper.selectList(new LambdaQueryWrapper<TableOrder>()
                .eq(TableOrder::getStatus, 0)
                .orderByDesc(TableOrder::getStartTime));
        for (TableOrder order : activeList) {
            Map<String, Object> orderMap = new HashMap<>();
            Table table = tableMapper.selectById(order.getTableId());
            orderMap.put("orderId", order.getId());
            orderMap.put("orderNo", order.getOrderNo());
            orderMap.put("tableId", order.getTableId());
            orderMap.put("tableNo", table != null ? table.getTableNo() : null);
            orderMap.put("startTime", order.getStartTime());
            orderMap.put("hourlyRate", order.getHourlyRate());
            
            long durationMinutes = Duration.between(order.getStartTime(), LocalDateTime.now()).toMinutes();
            orderMap.put("durationMinutes", durationMinutes);
            orderMap.put("durationDisplay", formatDuration(durationMinutes));
            
            BigDecimal currentAmount = calculateCurrentAmount(order.getHourlyRate(), durationMinutes);
            orderMap.put("currentAmount", currentAmount);
            
            if (order.getMemberId() != null) {
                Member member = memberMapper.selectById(order.getMemberId());
                orderMap.put("member", member != null ? Map.of(
                        "id", member.getId(),
                        "name", member.getName(),
                        "phone", member.getPhone(),
                        "balance", member.getBalance()
                ) : null);
            }
            
            activeOrders.add(orderMap);
        }
        result.put("activeOrders", activeOrders);

        return result;
    }

    private String formatDuration(long minutes) {
        long hours = minutes / 60;
        long mins = minutes % 60;
        if (hours > 0) {
            return hours + "小时" + mins + "分钟";
        }
        return mins + "分钟";
    }

    private BigDecimal calculateCurrentAmount(BigDecimal hourlyRate, long durationMinutes) {
        if (durationMinutes <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal minutes = BigDecimal.valueOf(durationMinutes);
        BigDecimal hours = minutes.divide(BigDecimal.valueOf(60), 4, java.math.RoundingMode.HALF_UP);
        return hourlyRate.multiply(hours).setScale(2, java.math.RoundingMode.HALF_UP);
    }
}
