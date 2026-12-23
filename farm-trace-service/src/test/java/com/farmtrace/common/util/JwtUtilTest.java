package com.farmtrace.common.util;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JwtUtil 单元测试
 */
class JwtUtilTest {

    @Test
    void createAndParse_shouldRoundTrip() {
        String token = JwtUtil.createToken(7L, "admin", "ADMIN");

        assertTrue(JwtUtil.verify(token));
        Claims claims = JwtUtil.parse(token);
        assertEquals("7", claims.getSubject());
        assertEquals("admin", claims.get("username"));
        assertEquals("ADMIN", claims.get("role"));
    }

    @Test
    void tamperedToken_shouldBeInvalid() {
        String token = JwtUtil.createToken(7L, "admin", "ADMIN");
        String tampered = token.substring(0, token.length() - 2) + "xx";

        assertFalse(JwtUtil.verify(tampered));
    }

    @Test
    void garbageToken_shouldBeInvalid() {
        assertFalse(JwtUtil.verify("not-a-jwt"));
        assertFalse(JwtUtil.verify("a.b.c"));
    }
}
