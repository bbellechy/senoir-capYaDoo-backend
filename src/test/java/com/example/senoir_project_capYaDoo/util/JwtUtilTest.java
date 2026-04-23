package com.example.senoir_project_capYaDoo.util;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;
    private final String secret = "testSecretKeyWithEnoughLengthForHS256Algorithm";
    private final long expiration = 3600000;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "jwtSecret", secret);
        ReflectionTestUtils.setField(jwtUtil, "jwtExpirationMs", expiration);
    }

    @Test
    void generateAndValidateToken() {
        String username = "testuser";
        String token = jwtUtil.generateToken(username);

        assertNotNull(token);
        assertTrue(jwtUtil.validateToken(token));
        assertEquals(username, jwtUtil.extractUsername(token));
    }

    @Test
    void validateInvalidToken() {
        assertFalse(jwtUtil.validateToken("invalidToken"));
    }

    @Test
    void isTokenValid_Success() {
        String token = jwtUtil.generateToken("user");
        assertTrue(jwtUtil.isTokenValid(token));
    }

    @Test
    void isTokenValid_Failure() {
        assertFalse(jwtUtil.isTokenValid("invalid"));
    }
}
