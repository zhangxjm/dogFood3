package com.billiard.util;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JwtUtil单元测试")
class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", "test-secret-key-2024-spring-boot-security-jwt-token-test-key-long-enough");
        ReflectionTestUtils.setField(jwtUtil, "expiration", 86400000L);
    }

    @Test
    @DisplayName("测试生成Token")
    void testGenerateToken() {
        String token = jwtUtil.generateToken(1L, "admin", "ADMIN");
        
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    @DisplayName("测试解析Token获取用户ID")
    void testGetUserIdFromToken() {
        Long expectedUserId = 1L;
        String token = jwtUtil.generateToken(expectedUserId, "admin", "ADMIN");
        
        Long actualUserId = jwtUtil.getUserIdFromToken(token);
        
        assertEquals(expectedUserId, actualUserId);
    }

    @Test
    @DisplayName("测试解析Token获取用户名")
    void testGetUsernameFromToken() {
        String expectedUsername = "admin";
        String token = jwtUtil.generateToken(1L, expectedUsername, "ADMIN");
        
        String actualUsername = jwtUtil.getUsernameFromToken(token);
        
        assertEquals(expectedUsername, actualUsername);
    }

    @Test
    @DisplayName("测试解析Token获取角色")
    void testGetRoleFromToken() {
        String expectedRole = "ADMIN";
        String token = jwtUtil.generateToken(1L, "admin", expectedRole);
        
        String actualRole = jwtUtil.getRoleFromToken(token);
        
        assertEquals(expectedRole, actualRole);
    }

    @Test
    @DisplayName("测试获取完整Claims")
    void testGetClaimsFromToken() {
        String token = jwtUtil.generateToken(1L, "admin", "ADMIN");
        
        Claims claims = jwtUtil.getClaimsFromToken(token);
        
        assertNotNull(claims);
        assertEquals("admin", claims.getSubject());
    }

    @Test
    @DisplayName("测试验证有效Token")
    void testValidateToken_Valid() {
        String token = jwtUtil.generateToken(1L, "admin", "ADMIN");
        
        assertTrue(jwtUtil.validateToken(token));
    }

    @Test
    @DisplayName("测试验证无效Token")
    void testValidateToken_Invalid() {
        String invalidToken = "invalid-token";
        
        assertFalse(jwtUtil.validateToken(invalidToken));
    }

    @Test
    @DisplayName("测试Token是否过期")
    void testIsTokenExpired_NotExpired() {
        String token = jwtUtil.generateToken(1L, "admin", "ADMIN");
        
        assertFalse(jwtUtil.isTokenExpired(token));
    }

    @Test
    @DisplayName("测试生成不同用户的Token")
    void testGenerateToken_DifferentUsers() {
        String token1 = jwtUtil.generateToken(1L, "admin", "ADMIN");
        String token2 = jwtUtil.generateToken(2L, "staff", "STAFF");
        
        assertNotEquals(token1, token2);
        
        Long userId1 = jwtUtil.getUserIdFromToken(token1);
        Long userId2 = jwtUtil.getUserIdFromToken(token2);
        
        assertEquals(1L, userId1);
        assertEquals(2L, userId2);
    }
}
