package com.interviewhub.util;

import com.interviewhub.config.AppProperties;
import com.interviewhub.security.JwtProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

@DisplayName("JwtProvider Tests")
class JwtProviderTest {

    private JwtProvider jwtProvider;
    private static final String SECRET = "my-super-secret-jwt-signing-key-for-testing-HS512-algorithm-2024";
    private static final long EXP_MS = 86400000L;

    @BeforeEach
    void setUp() {
        AppProperties appProperties = new AppProperties();
        AppProperties.Jwt jwt = new AppProperties.Jwt();
        jwt.setSecret(SECRET);
        jwt.setExpirationMs(EXP_MS);
        jwt.setRefreshExpirationMs(604800000L);
        appProperties.setJwt(jwt);
        jwtProvider = new JwtProvider(appProperties);
    }

    @Test
    @DisplayName("generateToken - should return non-null token")
    void generateToken_ReturnsToken() {
        String token = jwtProvider.generateToken("user-123");
        assertThat(token).isNotBlank();
    }

    @Test
    @DisplayName("validateToken - should return true for valid token")
    void validateToken_ValidToken() {
        String token = jwtProvider.generateToken("user-123");
        assertThat(jwtProvider.validateToken(token)).isTrue();
    }

    @Test
    @DisplayName("validateToken - should return false for invalid token")
    void validateToken_InvalidToken() {
        assertThat(jwtProvider.validateToken("not-a-real-jwt")).isFalse();
    }

    @Test
    @DisplayName("validateToken - should return false for tampered token")
    void validateToken_TamperedToken() {
        String token = jwtProvider.generateToken("user-123");
        String tampered = token + "tampered";
        assertThat(jwtProvider.validateToken(tampered)).isFalse();
    }

    @Test
    @DisplayName("getUserIdFromToken - should extract userId from token")
    void getUserIdFromToken_ExtractsId() {
        String token = jwtProvider.generateToken("user-123");
        String userId = jwtProvider.getUserIdFromToken(token);
        assertThat(userId).isEqualTo("user-123");
    }

    @Test
    @DisplayName("getUserIdFromToken - should return null for invalid token")
    void getUserIdFromToken_InvalidToken() {
        String userId = jwtProvider.getUserIdFromToken("invalid-token");
        assertThat(userId).isNull();
    }

    @Test
    @DisplayName("generateRefreshToken - should return different token than access token")
    void generateRefreshToken_DifferentFromAccessToken() {
        String accessToken = jwtProvider.generateToken("user-123");
        String refreshToken = jwtProvider.generateRefreshToken("user-123");
        assertThat(accessToken).isNotEqualTo(refreshToken);
    }
}

