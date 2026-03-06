package com.dhs.api.auth.jwt;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.context.ActiveProfiles;

import java.util.Collections;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, classes = {JwtTokenProvider.class})
@ActiveProfiles("test")
@DisplayName("JwtTokenProvider Tests")
class JwtTokenProviderTest {

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    private String testEmail;
    private UUID testUserId;
    private UserDetails testUserDetails;

    @BeforeEach
    void setUp() {
        testEmail = "test@example.com";
        testUserId = UUID.randomUUID();
        testUserDetails = new User(
                testEmail,
                "hashedPassword",
                true,
                true,
                true,
                true,
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"))
        );
    }

    @Test
    @DisplayName("Should generate valid access token")
    void testGenerateAccessToken() {
        // Act
        String token = jwtTokenProvider.generateAccessToken(testEmail, testUserId);

        // Assert
        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertTrue(token.contains("."));
    }

    @Test
    @DisplayName("Should generate valid refresh token")
    void testGenerateRefreshToken() {
        // Act
        String token = jwtTokenProvider.generateRefreshToken(testEmail, testUserId);

        // Assert
        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertTrue(token.contains("."));
    }

    @Test
    @DisplayName("Should extract email from access token")
    void testExtractEmailFromAccessToken() {
        // Arrange
        String token = jwtTokenProvider.generateAccessToken(testEmail, testUserId);

        // Act
        String extractedEmail = jwtTokenProvider.extractEmail(token);

        // Assert
        assertEquals(testEmail, extractedEmail);
    }

    @Test
    @DisplayName("Should extract userId from token")
    void testExtractUserId() {
        // Arrange
        String token = jwtTokenProvider.generateAccessToken(testEmail, testUserId);

        // Act
        UUID extractedId = jwtTokenProvider.extractUserId(token);

        // Assert
        assertEquals(testUserId, extractedId);
    }

    @Test
    @DisplayName("Should extract token type as access")
    void testExtractAccessTokenType() {
        // Arrange
        String token = jwtTokenProvider.generateAccessToken(testEmail, testUserId);

        // Act
        String tokenType = jwtTokenProvider.extractTokenType(token);

        // Assert
        assertEquals("access", tokenType);
    }

    @Test
    @DisplayName("Should extract token type as refresh")
    void testExtractRefreshTokenType() {
        // Arrange
        String token = jwtTokenProvider.generateRefreshToken(testEmail, testUserId);

        // Act
        String tokenType = jwtTokenProvider.extractTokenType(token);

        // Assert
        assertEquals("refresh", tokenType);
    }

    @Test
    @DisplayName("Should validate valid access token")
    void testValidateValidAccessToken() {
        // Arrange
        String token = jwtTokenProvider.generateAccessToken(testEmail, testUserId);

        // Act
        boolean isValid = jwtTokenProvider.isTokenValid(token, testUserDetails);

        // Assert
        assertTrue(isValid);
    }

    @Test
    @DisplayName("Should reject token with mismatched email")
    void testValidateTokenWithMismatchedEmail() {
        // Arrange
        String token = jwtTokenProvider.generateAccessToken("different@example.com", testUserId);
        UserDetails differentUser = new User(
                testEmail,
                "hashedPassword",
                true,
                true,
                true,
                true,
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"))
        );

        // Act
        boolean isValid = jwtTokenProvider.isTokenValid(token, differentUser);

        // Assert
        assertFalse(isValid);
    }

    @Test
    @DisplayName("Should reject invalid token signature")
    void testValidateInvalidTokenSignature() {
        // Arrange
        String invalidToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.invalid.signature";

        // Act
        boolean isValid = jwtTokenProvider.isTokenValid(invalidToken, testUserDetails);

        // Assert
        assertFalse(isValid);
    }

    @Test
    @DisplayName("Should reject malformed token")
    void testValidateMalformedToken() {
        // Arrange
        String malformedToken = "not-a-valid-token";

        // Act
        boolean isValid = jwtTokenProvider.isTokenValid(malformedToken, testUserDetails);

        // Assert
        assertFalse(isValid);
    }

    @Test
    @DisplayName("Access token should be valid immediately after generation")
    void testAccessTokenValidityWindow() {
        // Arrange
        String token = jwtTokenProvider.generateAccessToken(testEmail, testUserId);

        // Act
        boolean isValid = jwtTokenProvider.isTokenValid(token, testUserDetails);

        // Assert
        assertTrue(isValid);
    }

    @Test
    @DisplayName("Different calls should generate different tokens")
    void testTokenUniqueness() throws InterruptedException {
        // Act
        String token1 = jwtTokenProvider.generateAccessToken(testEmail, testUserId);
        Thread.sleep(10); // Small delay to ensure different issuedAt/exp times
        String token2 = jwtTokenProvider.generateAccessToken(testEmail, testUserId);

        // Assert
        assertNotEquals(token1, token2);
    }

    @Test
    @DisplayName("Should handle token extraction edge cases gracefully")
    void testExtractClaimFromInvalidToken() {
        // Arrange
        String invalidToken = "invalid.token.format";

        // Act & Assert
        assertThrows(JwtException.class, () -> jwtTokenProvider.extractEmail(invalidToken));
    }

    @Test
    @DisplayName("Access and refresh tokens should have different types")
    void testAccessAndRefreshTokenDifference() {
        // Arrange
        String accessToken = jwtTokenProvider.generateAccessToken(testEmail, testUserId);
        String refreshToken = jwtTokenProvider.generateRefreshToken(testEmail, testUserId);

        // Act
        String accessType = jwtTokenProvider.extractTokenType(accessToken);
        String refreshType = jwtTokenProvider.extractTokenType(refreshToken);

        // Assert
        assertEquals("access", accessType);
        assertEquals("refresh", refreshType);
        assertNotEquals(accessType, refreshType);
    }
}
