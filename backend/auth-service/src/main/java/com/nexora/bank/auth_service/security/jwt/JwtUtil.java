package com.nexora.bank.auth_service.security.jwt;

import com.nexora.bank.auth_service.security.userDetails.CustomUserDetails;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.function.Function;

/**
 * JwtUtil's main functions explanation:
 * - JwtUtil: Constructor that gets the secret key from application.yml.
 * - generateToken(): Used by Login Service, generates a token based on information from CustomUserDetails after successful authentication.
 * - validateToken(): Used by JWT Authentication Filter, validate the token and returns Claims for building Authentication object.
 * - getRemainingTime(): Used by Token Blacklist Service, calculates time until token expires (in milliseconds) for setting Redis TTL.
 */
@Slf4j
@Component
public class JwtUtil {

    private final SecretKey key;
    private final long expiration;
    private final long refreshExpiration;

    public JwtUtil(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration}") long expiration,
            @Value("${jwt.refresh-expiration}") long refreshExpiration
    ) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiration = expiration;
        this.refreshExpiration = refreshExpiration;
    }

    public String generateToken(CustomUserDetails customUserDetails) {
        Date now = new Date();
        return Jwts.builder()
                .subject(customUserDetails.getUsername())
                .claim("userId", customUserDetails.getId())
                .claim("role", customUserDetails.getRole().name())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expiration))
                .signWith(key)
                .compact();
    }

    public String generateRefreshToken(CustomUserDetails customUserDetails) {
        Date now = new Date();
        return Jwts.builder()
                .subject(customUserDetails.getUsername())
                .claim("userId", customUserDetails.getId())
                .claim("role", customUserDetails.getRole().name())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + refreshExpiration))
                .signWith(key)
                .compact();
    }

    public Claims validateToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException e) {
            log.error("Token has expired: {}", e.getMessage());
            throw new CredentialsExpiredException("Token has expired", e);
        } catch (Exception e) {
            log.error("Invalid token: {}", e.getMessage());
            throw new BadCredentialsException("Invalid token", e);
        }
    }

    public boolean isTokenValid(String token) {
        try {
            validateToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public Long extractUserId(String token) {
        String userId = extractClaim(token, claims -> claims.get("userId", String.class));
        return Long.parseLong(userId);
    }

    public long getRemainingTime(String token) {
        try {
            Date expiration = extractExpiration(token);
            long remaining = expiration.getTime() - System.currentTimeMillis();
            return Math.max(0, remaining);
        } catch (Exception e) {
            return 0;
        }
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        return claimsResolver.apply(validateToken(token));
    }
}