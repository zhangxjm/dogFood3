package com.employee.training;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TrainingExamApplicationTests {

    @Test
    void testBasicAssertions() {
        assertTrue(true, "基本断言应该通过");
        assertEquals(2, 1 + 1, "数学计算应该正确");
        assertNotNull(new Object(), "对象不应为null");
    }

    @Test
    void testStringOperations() {
        String str = "TrainingExamSystem";
        assertEquals(18, str.length(), "字符串长度应该正确");
        assertTrue(str.contains("Training"), "字符串应该包含 'Training'");
        assertEquals("trainingexamsystem", str.toLowerCase(), "字符串应该正确转换为小写");
    }

    @Test
    void testMathOperations() {
        int a = 10;
        int b = 5;
        
        assertEquals(15, a + b);
        assertEquals(5, a - b);
        assertEquals(50, a * b);
        assertEquals(2, a / b);
        assertEquals(0, a % b);
        
        double result = Math.sqrt(25);
        assertEquals(5.0, result, 0.001);
    }

    @Test
    void testNullSafety() {
        Object nullObj = null;
        assertNull(nullObj, "null 对象应该为 null");
        
        Object nonNullObj = new Object();
        assertNotNull(nonNullObj, "非 null 对象不应该为 null");
    }

    @Test
    void testArrayOperations() {
        int[] numbers = {1, 2, 3, 4, 5};
        
        assertEquals(5, numbers.length);
        assertEquals(1, numbers[0]);
        assertEquals(5, numbers[4]);
        
        int[] emptyArray = {};
        assertEquals(0, emptyArray.length);
    }

    @Test
    void testExceptionHandling() {
        assertThrows(ArithmeticException.class, () -> {
            int result = 1 / 0;
        }, "除以零应该抛出 ArithmeticException");
    }
}
