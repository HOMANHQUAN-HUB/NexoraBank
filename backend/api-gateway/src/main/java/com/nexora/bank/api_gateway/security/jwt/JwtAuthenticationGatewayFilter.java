package com.nexora.bank.api_gateway.security.jwt;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexora.bank.api_gateway.security.jwt.handler.GatewayErrorResponseWriter;
import io.jsonwebtoken.Claims;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
@Getter
@Setter
public class JwtAuthenticationGatewayFilter implements GlobalFilter, Ordered {

    private final JwtUtil jwtUtil;
    private final TokenBlacklistService tokenBlacklistService;
    private final ObjectMapper objectMapper;
    private final GatewayErrorResponseWriter errorResponseWriter;

    @Value("${gateway.secret}")
    private String gatewaySecret;

    /**
     * Flow:
     * 1. Skip public endpoints, still forward X-Gateway-Secret.
     * 2. Extract JWT from Authorization header.
     * 3. Validate token is not blacklisted.
     * 4. Validate JWT signature and expiry.
     * 5. Forward X-User-* headers + X-Gateway-Secret to downstream.
     */
    // Gateway filter — đơn giản hơn nhiều
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().value();
        HttpMethod method = request.getMethod();

        log.info("Gateway: {} {}", method, path);

        if (HttpMethod.OPTIONS.equals(method)) {
            return chain.filter(addGatewaySecret(exchange));
        }

        // Extract token
        String jwt = resolveToken(request);

        // Không có token → forward luôn, auth-service tự quyết
        if (jwt == null) {
            return chain.filter(addGatewaySecret(exchange));
        }

        // Check blacklist
        if (tokenBlacklistService.isBlacklisted(jwt)) {
            log.warn("Blocked blacklisted token");
            return errorResponseWriter.write(exchange, "Token has been revoked", HttpStatus.UNAUTHORIZED);
        }

        // Validate JWT
        try {
            Claims claims = jwtUtil.validateToken(jwt);

            Long userId = claims.get("userId", Long.class);
            String username = claims.getSubject();
            String role = claims.get("role", String.class);

            log.info("Authenticated: {} ({})", username, role);

            ServerHttpRequest mutatedRequest = request.mutate()
                    .header("X-User-Id", userId != null ? String.valueOf(userId) : "")
                    .header("X-User-Name", username)
                    .header("X-User-Role", role)
                    .header("X-Gateway-Secret", gatewaySecret)
                    .build();

            return chain.filter(exchange.mutate().request(mutatedRequest).build());

        } catch (CredentialsExpiredException e) {
            log.error("Token expired: {}", e.getMessage());
            return errorResponseWriter.write(exchange, "Token has expired", HttpStatus.UNAUTHORIZED);
        } catch (BadCredentialsException e) {
            log.error("Invalid token: {}", e.getMessage());
            return errorResponseWriter.write(exchange, "Invalid token", HttpStatus.UNAUTHORIZED);
        }
    }

    private String resolveToken(ServerHttpRequest request) {
        List<String> authHeaders = request.getHeaders().get("Authorization");
        if (authHeaders == null || authHeaders.isEmpty()) {
            return null;
        }
        String authHeader = authHeaders.get(0);
        if (!authHeader.startsWith("Bearer ")) {
            return null;
        }
        return authHeader.substring(7);
    }

    private ServerWebExchange addGatewaySecret(ServerWebExchange exchange) {
        ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                .header("X-Gateway-Secret", gatewaySecret)
                .build();
        return exchange.mutate().request(mutatedRequest).build();
    }

    @Override
    public int getOrder() {
        return -100;
    }
}
