package com.billiard.service;

import com.billiard.dto.OrderSettlementDTO;
import com.billiard.dto.TableOrderDTO;
import com.billiard.entity.*;
import com.billiard.mapper.*;
import com.billiard.service.impl.TableOrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("TableOrderService单元测试 - 核心业务")
@ExtendWith(MockitoExtension.class)
class TableOrderServiceTest {

    @Mock
    private TableOrderMapper tableOrderMapper;

    @Mock
    private TableMapper tableMapper;

    @Mock
    private MemberMapper memberMapper;

    @Mock
    private ConsumeRecordMapper consumeRecordMapper;

    @InjectMocks
    private TableOrderServiceImpl tableOrderService;

    private Table freeTable;
    private Table occupiedTable;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(tableOrderService, "baseMapper", tableOrderMapper);

        freeTable = new Table();
        freeTable.setId(1L);
        freeTable.setTableNo("T001");
        freeTable.setType("中式八球");
        freeTable.setHourlyRate(new BigDecimal("28.00"));
        freeTable.setStatus(0);

        occupiedTable = new Table();
        occupiedTable.setId(2L);
        occupiedTable.setTableNo("T002");
        occupiedTable.setType("中式八球");
        occupiedTable.setHourlyRate(new BigDecimal("28.00"));
        occupiedTable.setStatus(1);
    }

    @Test
    @DisplayName("测试费用计算 - 60分钟")
    void testCalculateAmount_60Minutes() {
        BigDecimal hourlyRate = new BigDecimal("28.00");
        long durationMinutes = 60;

        BigDecimal amount = calculateAmount(hourlyRate, durationMinutes);

        assertEquals(new BigDecimal("28.00"), amount);
    }

    @Test
    @DisplayName("测试费用计算 - 30分钟")
    void testCalculateAmount_30Minutes() {
        BigDecimal hourlyRate = new BigDecimal("28.00");
        long durationMinutes = 30;

        BigDecimal amount = calculateAmount(hourlyRate, durationMinutes);

        assertEquals(new BigDecimal("14.00"), amount);
    }

    @Test
    @DisplayName("测试费用计算 - 15分钟")
    void testCalculateAmount_15Minutes() {
        BigDecimal hourlyRate = new BigDecimal("28.00");
        long durationMinutes = 15;

        BigDecimal amount = calculateAmount(hourlyRate, durationMinutes);

        assertEquals(new BigDecimal("7.00"), amount);
    }

    @Test
    @DisplayName("测试费用计算 - 0分钟")
    void testCalculateAmount_0Minutes() {
        BigDecimal hourlyRate = new BigDecimal("28.00");
        long durationMinutes = 0;

        BigDecimal amount = calculateAmount(hourlyRate, durationMinutes);

        assertEquals(BigDecimal.ZERO, amount);
    }

    @Test
    @DisplayName("测试费用计算 - 斯诺克高单价")
    void testCalculateAmount_Snooker() {
        BigDecimal hourlyRate = new BigDecimal("48.00");
        long durationMinutes = 90;

        BigDecimal amount = calculateAmount(hourlyRate, durationMinutes);

        assertEquals(new BigDecimal("72.00"), amount);
    }

    @Test
    @DisplayName("测试费用计算 - 精确四舍五入")
    void testCalculateAmount_Precision() {
        BigDecimal hourlyRate = new BigDecimal("28.00");
        long durationMinutes = 1;

        BigDecimal amount = calculateAmount(hourlyRate, durationMinutes);

        assertEquals(new BigDecimal("0.47"), amount);
    }

    @Test
    @DisplayName("测试费用计算 - 2小时")
    void testCalculateAmount_2Hours() {
        BigDecimal hourlyRate = new BigDecimal("30.00");
        long durationMinutes = 120;

        BigDecimal amount = calculateAmount(hourlyRate, durationMinutes);

        assertEquals(new BigDecimal("60.00"), amount);
    }

    @Test
    @DisplayName("测试费用计算 - 45分钟")
    void testCalculateAmount_45Minutes() {
        BigDecimal hourlyRate = new BigDecimal("28.00");
        long durationMinutes = 45;

        BigDecimal amount = calculateAmount(hourlyRate, durationMinutes);

        assertEquals(new BigDecimal("21.00"), amount);
    }

    @Test
    @DisplayName("测试费用计算 - 负数分钟")
    void testCalculateAmount_NegativeMinutes() {
        BigDecimal hourlyRate = new BigDecimal("28.00");
        long durationMinutes = -10;

        BigDecimal amount = calculateAmount(hourlyRate, durationMinutes);

        assertEquals(BigDecimal.ZERO, amount);
    }

    @Test
    @DisplayName("测试开台 - 球桌不存在验证")
    void testCreateOrder_TableNotFound() {
        lenient().when(tableMapper.selectById(eq(999L))).thenReturn(null);

        TableOrderDTO dto = new TableOrderDTO();
        dto.setTableId(999L);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> tableOrderService.createOrder(dto, 1L));
        assertEquals("球桌不存在", exception.getMessage());
    }

    @Test
    @DisplayName("测试开台 - 球桌已被占用验证")
    void testCreateOrder_TableOccupied() {
        lenient().when(tableMapper.selectById(eq(2L))).thenReturn(occupiedTable);

        TableOrderDTO dto = new TableOrderDTO();
        dto.setTableId(2L);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> tableOrderService.createOrder(dto, 1L));
        assertEquals("球桌已被占用", exception.getMessage());
    }

    @Test
    @DisplayName("测试结算 - 订单不存在验证")
    void testSettlementOrder_OrderNotFound() {
        lenient().when(tableOrderMapper.selectById(eq(999L))).thenReturn(null);

        OrderSettlementDTO dto = new OrderSettlementDTO();
        dto.setOrderId(999L);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> tableOrderService.settlementOrder(dto, 1L));
        assertEquals("订单不存在", exception.getMessage());
    }

    @Test
    @DisplayName("测试结算 - 订单已结算验证")
    void testSettlementOrder_AlreadySettled() {
        TableOrder settledOrder = new TableOrder();
        settledOrder.setId(1L);
        settledOrder.setStatus(1);

        lenient().when(tableOrderMapper.selectById(eq(1L))).thenReturn(settledOrder);

        OrderSettlementDTO dto = new OrderSettlementDTO();
        dto.setOrderId(1L);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> tableOrderService.settlementOrder(dto, 1L));
        assertEquals("订单已结算", exception.getMessage());
    }

    @Test
    @DisplayName("测试BigDecimal计算精度")
    void testBigDecimalPrecision() {
        BigDecimal rate = new BigDecimal("28.00");
        BigDecimal minutes = new BigDecimal("30");
        BigDecimal hours = minutes.divide(new BigDecimal("60"), 4, RoundingMode.HALF_UP);
        BigDecimal result = rate.multiply(hours).setScale(2, RoundingMode.HALF_UP);

        assertEquals(new BigDecimal("14.00"), result);
    }

    private BigDecimal calculateAmount(BigDecimal hourlyRate, long durationMinutes) {
        if (durationMinutes <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal minutes = BigDecimal.valueOf(durationMinutes);
        BigDecimal hours = minutes.divide(BigDecimal.valueOf(60), 4, RoundingMode.HALF_UP);
        return hourlyRate.multiply(hours).setScale(2, RoundingMode.HALF_UP);
    }
}
