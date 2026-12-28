package com.sparkroom.auth;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String SECRET = "test-secret-key-must-be-at-least-32-bytes-long-123456";
    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        // Tự tạo thẳng bằng `new` (không cần bật Spring!)
        jwtService = new JwtService(SECRET, 60_000L);
    }

    @Test
    void generateToken_shouldBeValidAndContainUsername() {
        // Arrange
        User user = new User("cuong27", "cuong27@gmail.com", "hashed_pw", "Cuong Nguyen");

        // Act
        String token = jwtService.generateToken(user);

        // Assert
        assertTrue(jwtService.isTokenValid(token));
        assertEquals("cuong27", jwtService.extractUsername(token));
    }

    @Test
    void isTokenValid_shouldReturnFalseWhenTokenIsTampered() {
        // Arrange
        User user = new User("cuong27", "cuong27@gmail.com", "hashed_pw", "Cuong Nguyen");
        String token = jwtService.generateToken(user);
        char lastChar = token.charAt(token.length() - 1);
        String tampered = token.substring(0, token.length() - 1) + (lastChar == 'a' ? 'b' : 'a');

        // Act & Assert
        assertFalse(jwtService.isTokenValid(tampered));
    }

    @Test
    void isTokenValid_shouldReturnFalseWhenSignedWithDifferentSecret() {
        // Arrange
        JwtService otherService = new JwtService(
                "another-completely-different-secret-key-32-bytes-plus", 60_000L
        );
        User user = new User("cuong27", "cuong27@gmail.com", "hashed_pw", "Cuong Nguyen");
        String forgedToken = otherService.generateToken(user);

        // Act & Assert
        assertFalse(jwtService.isTokenValid(forgedToken));
    }

    @Test
    void isTokenValid_shouldReturnFalseWhenTokenIsExpired() {
        // Arrange: hạn sử dụng -1000ms (hết hạn 1 giây trước!)
        JwtService expiredService = new JwtService(SECRET, -1000L);
        User user = new User("cuong27", "cuong27@gmail.com", "hashed_pw", "Cuong Nguyen");
        String expiredToken = expiredService.generateToken(user);

        // Act & Assert
        assertFalse(jwtService.isTokenValid(expiredToken));
    }
}