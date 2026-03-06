package com.dhs.api.auth.jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

@Slf4j
@Component
public class JwtTokenProvider {

    /**
     * Secret key for signing JWT tokens
    */
    @Value("${app.jwt.secret}")
    private String jwtSecret;

    /**
     * Access token expiration time
     */
    @Value("${app.jwt.access-token-expiration-ms}")
    private long accessTokenExpirationMs;

    /**
     * Refresh token expiration time
     */
    @Value("${app.jwt.refresh-token-expiration-ms}")
    private long refreshTokenExpirationMs;

    /**
     * Generates an access token based on the given email and userId.
     * The generated token will contain the userId and type="access" as claims,
     * and will expire after the configured access token expiration time.
     * @param email the email address associated with the user
     * @param userId the unique ID of the user
     * @return a JWT access token
     */
    public String generateAccessToken(String email, UUID userId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId.toString());
        claims.put("type", "access");
        return buildToken(claims, email, accessTokenExpirationMs);
    }

    /**
     * Generates a refresh token based on the given email and userId.
     * The generated token will contain the userId and type="refresh" as claims,
     * and will expire after the configured refresh token expiration time.
     * @param email the email address associated with the user
     * @param userId the unique ID of the user
     * @return a JWT refresh token
     */
    public String generateRefreshToken(String email, UUID userId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId.toString());
        claims.put("type", "refresh");
        return buildToken(claims, email, refreshTokenExpirationMs);
    }

    /**
     * Builds a JWT token based on the given claims, subject, and expiration time.
     * The generated token will contain the provided claims, subject, and expiration time,
     * and will be signed with the configured signing key.
     * @param claims the JWT claims to include in the token
     * @param subject the subject of the JWT token
     * @param expirationMs the expiration time of the JWT token in milliseconds
     * @return a JWT token
     */
    private String buildToken(Map<String, Object> claims, String subject, long expirationMs) {
        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * Extracts the email address from the given JWT token.
     * The email address is stored as the subject claim in the JWT token.
     * @param token the JWT token to extract the email address from
     * @return the email address associated with the user
     */
    public String extractEmail(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Extracts the user ID from the given JWT token.
     * The user ID is stored as the "userId" claim in the JWT token.
     * @param token the JWT token to extract the user ID from
     * @return the user ID associated with the user
     */
    public UUID extractUserId(String token) {
        String userId = extractClaim(token, claims -> claims.get("userId", String.class));
        return UUID.fromString(userId);
    }


    /**
     * Extracts the type of the JWT token.
     * The type is stored as the "type" claim in the JWT token.
     * @param token the JWT token to extract the type from
     * @return the type associated with the token (e.g. "access", "refresh")
     */
    public String extractTokenType(String token) {
        return extractClaim(token, claims -> claims.get("type", String.class));
    }

    /**
     * Extracts a claim from the given JWT token.
     * The claimsResolver function is used to extract the claim from the Claims object.
     * The extracted claim is returned as the result of this method.
     * @param token the JWT token to extract the claim from
     * @param claimsResolver a function that takes the Claims object as input and returns the extracted claim
     * @return the extracted claim
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Validates a JWT token against the given user details.
     * The token is considered valid if its subject (email) matches the user details' username,
     * and the token has not expired.
     * If the token is invalid (e.g. malformed, expired, or signed with an invalid key),
     * or if the token's subject does not match the user details' username, this method returns false.
     * @param token the JWT token to validate
     * @param userDetails the user details to validate the token against
     * @return true if the token is valid, false otherwise
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            final String email = extractEmail(token);
            return email.equals(userDetails.getUsername()) && !isTokenExpired(token);
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("Invalid JWT token: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Checks if the given JWT token has expired.
     * The token is considered expired if its expiration date is before the current date.
     * @param token the JWT token to check for expiration
     * @return true if the token has expired, false otherwise
     */
    private boolean isTokenExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }

    /**
     * Extracts all claims from the given JWT token.
     * The extracted claims are returned as a Claims object.
     * @param token the JWT token to extract the claims from
     * @return the extracted claims
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Returns the secret key used for signing JWT tokens.
     * The secret key is derived from the configured JWT secret.
     * @return the secret key used for signing JWT tokens
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
