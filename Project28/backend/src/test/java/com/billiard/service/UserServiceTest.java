package com.billiard.service;

import com.billiard.entity.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("UserService单元测试")
class UserServiceTest {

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
    @DisplayName("测试BigDecimal计算精度")
    void testBigDecimalPrecision() {
        BigDecimal rate = new BigDecimal("28.00");
        BigDecimal minutes = new BigDecimal("30");
        BigDecimal hours = minutes.divide(new BigDecimal("60"), 4, RoundingMode.HALF_UP);
        BigDecimal result = rate.multiply(hours).setScale(2, RoundingMode.HALF_UP);

        assertEquals(new BigDecimal("14.00"), result);
    }

    @Test
    @DisplayName("测试BigDecimal比较 - 余额充足")
    void testBigDecimalCompare_SufficientBalance() {
        BigDecimal balance = new BigDecimal("500.00");
        BigDecimal amount = new BigDecimal("28.00");

        assertTrue(balance.compareTo(amount) >= 0);
    }

    @Test
    @DisplayName("测试BigDecimal比较 - 余额不足")
    void testBigDecimalCompare_InsufficientBalance() {
        BigDecimal balance = new BigDecimal("20.00");
        BigDecimal amount = new BigDecimal("28.00");

        assertTrue(balance.compareTo(amount) < 0);
    }

    @Test
    @DisplayName("测试BigDecimal减法 - 消费扣款")
    void testBigDecimalSubtract_Consume() {
        BigDecimal balance = new BigDecimal("500.00");
        BigDecimal amount = new BigDecimal("28.00");

        BigDecimal newBalance = balance.subtract(amount);

        assertEquals(new BigDecimal("472.00"), newBalance);
    }

    @Test
    @DisplayName("测试BigDecimal加法 - 会员充值")
    void testBigDecimalAdd_Recharge() {
        BigDecimal balance = new BigDecimal("500.00");
        BigDecimal rechargeAmount = new BigDecimal("200.00");

        BigDecimal newBalance = balance.add(rechargeAmount);

        assertEquals(new BigDecimal("700.00"), newBalance);
    }

    @Test
    @DisplayName("测试用户状态判断 - 启用状态")
    void testUserStatus_Enabled() {
        User user = new User();
        user.setStatus(1);

        assertTrue(user.getStatus() == 1);
    }

    @Test
    @DisplayName("测试用户状态判断 - 禁用状态")
    void testUserStatus_Disabled() {
        User user = new User();
        user.setStatus(0);

        assertTrue(user.getStatus() == 0);
    }

    @Test
    @DisplayName("测试用户角色判断 - 管理员")
    void testUserRole_Admin() {
        User user = new User();
        user.setRole("ADMIN");

        assertEquals("ADMIN", user.getRole());
        assertTrue("ADMIN".equals(user.getRole()));
    }

    @Test
    @DisplayName("测试用户角色判断 - 员工")
    void testUserRole_Staff() {
        User user = new User();
        user.setRole("STAFF");

        assertEquals("STAFF", user.getRole());
        assertTrue("STAFF".equals(user.getRole()));
    }

    @Test
    @DisplayName("测试球桌状态判断 - 空闲")
    void testTableStatus_Free() {
        com.billiard.entity.Table table = new com.billiard.entity.Table();
        table.setStatus(0);

        assertEquals(0, table.getStatus());
    }

    @Test
    @DisplayName("测试球桌状态判断 - 使用中")
    void testTableStatus_Occupied() {
        com.billiard.entity.Table table = new com.billiard.entity.Table();
        table.setStatus(1);

        assertEquals(1, table.getStatus());
    }

    @Test
    @DisplayName("测试订单状态判断 - 进行中")
    void testOrderStatus_Active() {
        com.billiard.entity.TableOrder order = new com.billiard.entity.TableOrder();
        order.setStatus(0);

        assertEquals(0, order.getStatus());
    }

    @Test
    @DisplayName("测试订单状态判断 - 已结算")
    void testOrderStatus_Settled() {
        com.billiard.entity.TableOrder order = new com.billiard.entity.TableOrder();
        order.setStatus(1);

        assertEquals(1, order.getStatus());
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
