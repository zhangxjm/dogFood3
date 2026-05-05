package com.employee.training.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@DisplayName("JWT Token 测试")
class JwtTokenUtilTest {

    private JwtTokenUtil jwtTokenUtil;
    
    private static final String TEST_SECRET = "TestSecretKeyForJwtTokenGenerationVeryLongKey12345678TestSecretKeyForJwtTokenGenerationVeryLongKey12345678";
    private static final long TEST_EXPIRATION = 86400000L; // 24小时

    @BeforeEach
    void setUp() {
        jwtTokenUtil = new JwtTokenUtil();
        ReflectionTestUtils.setField(jwtTokenUtil, "secret", TEST_SECRET);
        ReflectionTestUtils.setField(jwtTokenUtil, "expiration", TEST_EXPIRATION);
    }

    @Test
    @DisplayName("测试 Token 生成")
    void testGenerateToken() {
        String username = "admin";
        String role = "ADMIN";
        
        String token = jwtTokenUtil.generateToken(username, role);
        
        assertNotNull(token, "Token不应为null");
        assertFalse(token.isEmpty(), "Token不应为空");
        
        System.out.println("\n=== 生成的 JWT Token ===");
        System.out.println("Token: " + token);
        System.out.println("用户名: " + username);
        System.out.println("角色: " + role);
    }

    @Test
    @DisplayName("测试从 Token 解析用户名")
    void testGetUsernameFromToken() {
        String username = "employee";
        String role = "USER";
        
        String token = jwtTokenUtil.generateToken(username, role);
        String extractedUsername = jwtTokenUtil.getUsernameFromToken(token);
        
        assertEquals(username, extractedUsername, "解析出的用户名应该匹配");
    }

    @Test
    @DisplayName("测试从 Token 解析角色")
    void testGetRoleFromToken() {
        String username = "admin";
        String role = "ADMIN";
        
        String token = jwtTokenUtil.generateToken(username, role);
        String extractedRole = jwtTokenUtil.getRoleFromToken(token);
        
        assertEquals(role, extractedRole, "解析出的角色应该匹配");
    }

    @Test
    @DisplayName("测试 Token 验证")
    void testValidateToken() {
        String username = "testUser";
        String role = "USER";
        
        String token = jwtTokenUtil.generateToken(username, role);
        
        assertTrue(jwtTokenUtil.validateToken(token, username), "Token验证应该通过");
        assertFalse(jwtTokenUtil.validateToken(token, "wrongUser"), "错误的用户名验证应该失败");
    }

    @Test
    @DisplayName("测试 Token 过期时间")
    void testTokenExpiration() {
        String username = "test";
        String role = "USER";
        
        String token = jwtTokenUtil.generateToken(username, role);
        Date expiration = jwtTokenUtil.getExpirationDateFromToken(token);
        
        assertNotNull(expiration, "过期时间不应为null");
        assertTrue(expiration.after(new Date()), "Token应该在未来过期");
        
        Date now = new Date();
        long expectedExpirationTime = now.getTime() + TEST_EXPIRATION;
        long actualExpirationTime = expiration.getTime();
        
        assertTrue(Math.abs(actualExpirationTime - expectedExpirationTime) < 10000, 
            "过期时间应该在预期范围内（允许10秒误差）");
    }

    @Test
    @DisplayName("测试 Token 未过期")
    void testTokenNotExpired() {
        String token = jwtTokenUtil.generateToken("test", "USER");
        
        assertFalse(jwtTokenUtil.isTokenExpired(token), "新生成的Token不应过期");
    }

    @Test
    @DisplayName("测试管理员 Token")
    void testAdminToken() {
        String username = "admin";
        String role = "ADMIN";
        
        String token = jwtTokenUtil.generateToken(username, role);
        
        assertEquals(username, jwtTokenUtil.getUsernameFromToken(token));
        assertEquals(role, jwtTokenUtil.getRoleFromToken(token));
        assertTrue(jwtTokenUtil.validateToken(token, username));
    }

    @Test
    @DisplayName("测试员工 Token")
    void testEmployeeToken() {
        String username = "employee";
        String role = "USER";
        
        String token = jwtTokenUtil.generateToken(username, role);
        
        assertEquals(username, jwtTokenUtil.getUsernameFromToken(token));
        assertEquals(role, jwtTokenUtil.getRoleFromToken(token));
        assertTrue(jwtTokenUtil.validateToken(token, username));
    }

    @Test
    @DisplayName("测试 Token 解析完整信息")
    void testTokenFullParse() {
        String username = "testUser";
        String role = "ADMIN";
        
        String token = jwtTokenUtil.generateToken(username, role);
        
        System.out.println("\n=== Token 完整解析 ===");
        System.out.println("Token: " + token);
        System.out.println("用户名: " + jwtTokenUtil.getUsernameFromToken(token));
        System.out.println("角色: " + jwtTokenUtil.getRoleFromToken(token));
        System.out.println("过期时间: " + jwtTokenUtil.getExpirationDateFromToken(token));
        System.out.println("是否过期: " + jwtTokenUtil.isTokenExpired(token));
        
        assertNotNull(jwtTokenUtil.getUsernameFromToken(token));
        assertNotNull(jwtTokenUtil.getRoleFromToken(token));
        assertNotNull(jwtTokenUtil.getExpirationDateFromToken(token));
    }

    @Test
    @DisplayName("测试手动生成和解析 Token")
    void testManualTokenGeneration() {
        String username = "manualUser";
        String role = "USER";
        
        SecretKey key = Keys.hmacShaKeyFor(TEST_SECRET.getBytes(StandardCharsets.UTF_8));
        Date now = new Date();
        Date expirationDate = new Date(now.getTime() + TEST_EXPIRATION);
        
        Map<String, Object> claims = new HashMap<>();
        claims.put("username", username);
        claims.put("role", role);
        
        String manualToken = Jwts.builder()
                .claims(claims)
                .subject(username)
                .issuedAt(now)
                .expiration(expirationDate)
                .signWith(key)
                .compact();
        
        Claims parsedClaims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(manualToken)
                .getPayload();
        
        assertEquals(username, parsedClaims.getSubject());
        assertEquals(role, parsedClaims.get("role"));
        assertEquals(username, parsedClaims.get("username"));
    }
}
