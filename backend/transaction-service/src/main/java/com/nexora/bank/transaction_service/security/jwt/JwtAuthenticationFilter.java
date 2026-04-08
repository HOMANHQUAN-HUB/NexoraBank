package com.nexora.bank.transaction_service.security.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final TokenAuthentication tokenAuthentication;

    @Value("${gateway.secret}")
    private String gatewaySecret;

    /**
     * Flow:
     * 1. Verify request came from Gateway via X-Gateway-Secret.
     * 2. Build SecurityContext from X-User-* headers forwarded by Gateway.
     * 3. Continue filter chain for authorization check.
     *
     * Note: JWT validation and blacklist check are handled at Gateway level.
     *
     * @param request
     * @param response
     * @param filterChain
     * @throws ServletException
     * @throws IOException
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        // 1. Block requests that bypass Gateway
        if (!isFromGateway(request)) {
            log.warn("Request blocked: not from Gateway. Path: {}", request.getRequestURI());
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        // 2. Set SecurityContext from forwarded headers (if present)
        tokenAuthentication.authenticateFromHeaders(request);

        filterChain.doFilter(request, response);
    }

    private boolean isFromGateway(HttpServletRequest request) {
        return gatewaySecret.equals(request.getHeader("X-Gateway-Secret"));
    }

    private String resolveToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }
        return authHeader.substring(7);
    }
}