package com.employee.training.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@DisplayName("密码加密测试")
class PasswordEncoderTest {

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Test
    @DisplayName("测试密码加密")
    void testPasswordEncode() {
        String rawPassword = "admin123";
        String encodedPassword = passwordEncoder.encode(rawPassword);
        
        assertNotNull(encodedPassword, "加密后的密码不应为null");
        assertNotEquals(rawPassword, encodedPassword, "加密后的密码应与原密码不同");
        assertTrue(encodedPassword.startsWith("$2a$"), "BCrypt密码应以$2a$开头");
        
        System.out.println("原始密码: " + rawPassword);
        System.out.println("加密密码: " + encodedPassword);
    }

    @Test
    @DisplayName("测试密码匹配 - 管理员密码")
    void testPasswordMatch_Admin() {
        String rawPassword = "admin123";
        String encodedPassword = passwordEncoder.encode(rawPassword);
        
        assertTrue(passwordEncoder.matches(rawPassword, encodedPassword), "密码应该匹配");
        assertFalse(passwordEncoder.matches("wrongpassword", encodedPassword), "错误密码不应匹配");
    }

    @Test
    @DisplayName("测试密码匹配 - 员工密码")
    void testPasswordMatch_Employee() {
        String rawPassword = "123456";
        String encodedPassword = passwordEncoder.encode(rawPassword);
        
        assertTrue(passwordEncoder.matches(rawPassword, encodedPassword), "密码应该匹配");
        assertFalse(passwordEncoder.matches("654321", encodedPassword), "错误密码不应匹配");
    }

    @Test
    @DisplayName("测试多次加密产生不同哈希")
    void testDifferentHashes() {
        String password = "testPassword123";
        
        String hash1 = passwordEncoder.encode(password);
        String hash2 = passwordEncoder.encode(password);
        
        assertNotEquals(hash1, hash2, "每次加密应产生不同的哈希值");
        assertTrue(passwordEncoder.matches(password, hash1), "第一个哈希应该匹配");
        assertTrue(passwordEncoder.matches(password, hash2), "第二个哈希应该匹配");
    }

    @Test
    @DisplayName("测试边界情况 - 空密码")
    void testEdgeCase_EmptyPassword() {
        String emptyPassword = "";
        String encoded = passwordEncoder.encode(emptyPassword);
        
        assertTrue(passwordEncoder.matches("", encoded), "空密码应该匹配");
        assertFalse(passwordEncoder.matches("notEmpty", encoded), "非空密码不应匹配");
    }

    @Test
    @DisplayName("测试边界情况 - 长密码")
    void testEdgeCase_LongPassword() {
        String longPassword = "ThisIsAVeryLongPassword1234567890!@#$%^&*()";
        String encoded = passwordEncoder.encode(longPassword);
        
        assertTrue(passwordEncoder.matches(longPassword, encoded), "长密码应该匹配");
        assertFalse(passwordEncoder.matches("WrongPassword", encoded), "错误密码不应匹配");
    }

    @Test
    @DisplayName("测试默认账号密码加密")
    void testDefaultAccounts() {
        String adminPassword = "admin123";
        String employeePassword = "123456";
        
        String adminEncoded = passwordEncoder.encode(adminPassword);
        String employeeEncoded = passwordEncoder.encode(employeePassword);
        
        System.out.println("\n=== 默认账号加密密码 ===");
        System.out.println("管理员账号: admin");
        System.out.println("管理员密码(原始): admin123");
        System.out.println("管理员密码(加密): " + adminEncoded);
        System.out.println();
        System.out.println("员工账号: employee");
        System.out.println("员工密码(原始): 123456");
        System.out.println("员工密码(加密): " + employeeEncoded);
        
        assertTrue(passwordEncoder.matches(adminPassword, adminEncoded), "管理员密码应该匹配");
        assertTrue(passwordEncoder.matches(employeePassword, employeeEncoded), "员工密码应该匹配");
    }
}
