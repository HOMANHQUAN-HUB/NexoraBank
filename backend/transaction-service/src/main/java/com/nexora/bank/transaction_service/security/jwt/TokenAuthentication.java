package com.nexora.bank.transaction_service.security.jwt;

import com.nexora.bank.transaction_service.enums.userDetails.Role;
import com.nexora.bank.transaction_service.security.userDetails.CustomUserDetails;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TokenAuthentication {

    /**
     * Used by UserContextFilter: build SecurityContext
     * from X-User-* headers forwarded by Gateway.
     * No-op if headers are absent (public endpoints).
     */
    public void authenticateFromHeaders(HttpServletRequest request) {
        String userId = request.getHeader("X-User-Id");
        String username = request.getHeader("X-User-Name");
        String role = request.getHeader("X-User-Role");

        if (username == null || role == null) {
            log.debug("No user headers found, skipping authentication");
            return;
        }

        CustomUserDetails userDetails = CustomUserDetails.builder()
                .id(userId != null ? Long.parseLong(userId) : null)
                .username(username)
                .role(Role.valueOf(role))
                .build();

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );

        authentication.setDetails(
                new WebAuthenticationDetailsSource().buildDetails(request)
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        log.info("Authenticated from headers: {} ({})", username, role);
    }
}