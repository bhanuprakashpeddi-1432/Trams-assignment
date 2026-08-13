package com.bhanu.userservice.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link JwtService}.
 * No Spring context needed — JwtService is instantiated directly.
 */
class JwtServiceTest {

    private static final String TEST_SECRET =
            "this-is-a-test-secret-key-that-must-be-at-least-256-bits-long-for-hmac-sha256";
    private static final long EXPIRATION_MS = 3600000; // 1 hour

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(TEST_SECRET, EXPIRATION_MS);
    }

    @Test
    @DisplayName("Should generate a non-null token")
    void generateToken_returnsNonNullToken() {
        UUID userId = UUID.randomUUID();
        String token = jwtService.generateToken(userId, "test@example.com", "USER");

        assertThat(token).isNotNull().isNotBlank();
    }

    @Test
    @DisplayName("Should extract correct user ID from token")
    void extractUserId_returnsCorrectId() {
        UUID userId = UUID.randomUUID();
        String token = jwtService.generateToken(userId, "test@example.com", "USER");

        String extractedId = jwtService.extractUserId(token);

        assertThat(extractedId).isEqualTo(userId.toString());
    }

    @Test
    @DisplayName("Should extract correct email from token")
    void extractEmail_returnsCorrectEmail() {
        UUID userId = UUID.randomUUID();
        String email = "bhanu@example.com";
        String token = jwtService.generateToken(userId, email, "USER");

        String extractedEmail = jwtService.extractEmail(token);

        assertThat(extractedEmail).isEqualTo(email);
    }

    @Test
    @DisplayName("Should extract correct role from token")
    void extractRole_returnsCorrectRole() {
        UUID userId = UUID.randomUUID();
        String token = jwtService.generateToken(userId, "test@example.com", "ADMIN");

        String extractedRole = jwtService.extractRole(token);

        assertThat(extractedRole).isEqualTo("ADMIN");
    }

    @Test
    @DisplayName("Should validate a valid token")
    void isTokenValid_withValidToken_returnsTrue() {
        UUID userId = UUID.randomUUID();
        String token = jwtService.generateToken(userId, "test@example.com", "USER");

        boolean isValid = jwtService.isTokenValid(token, userId.toString());

        assertThat(isValid).isTrue();
    }

    @Test
    @DisplayName("Should reject token with wrong user ID")
    void isTokenValid_withWrongUserId_returnsFalse() {
        UUID userId = UUID.randomUUID();
        String token = jwtService.generateToken(userId, "test@example.com", "USER");

        boolean isValid = jwtService.isTokenValid(token, UUID.randomUUID().toString());

        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("Should reject expired token")
    void isTokenValid_withExpiredToken_returnsFalse() {
        // Create a JwtService with 0ms expiration (instant expiry)
        JwtService expiredJwtService = new JwtService(TEST_SECRET, 0);
        UUID userId = UUID.randomUUID();
        String token = expiredJwtService.generateToken(userId, "test@example.com", "USER");

        boolean isValid = expiredJwtService.isTokenValid(token, userId.toString());

        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("Should reject malformed token")
    void isTokenValid_withMalformedToken_returnsFalse() {
        boolean isValid = jwtService.isTokenValid("not.a.valid.token", "some-id");

        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("Should return correct expiration in seconds")
    void getExpirationSeconds_returnsCorrectValue() {
        long seconds = jwtService.getExpirationSeconds();

        assertThat(seconds).isEqualTo(3600);
    }
}
