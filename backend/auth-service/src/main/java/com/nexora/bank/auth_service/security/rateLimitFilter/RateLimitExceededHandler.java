package com.nexora.bank.auth_service.security.rateLimitFilter;

import com.nexora.bank.auth_service.dto.error.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class RateLimitExceededHandler {

    private final RateLimitBucketService bucketService;
    private final ObjectMapper objectMapper;

    public void handleExceeded(HttpServletRequest request, HttpServletResponse response, String ip) throws IOException {
        log.warn("Rate limit exceeded for IP: {} on URI: {}", ip, request.getRequestURI());

        ErrorResponse errorResponse = ErrorResponse.builder()
                .success(false)
                .message("Too many login attempts. Please try again later.")
                .status(HttpStatus.TOO_MANY_REQUESTS.value())
                .timestamp(LocalDateTime.now())
                .path(request.getRequestURI())
                .build();

        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Retry-After", String.valueOf(bucketService.getRefillDurationSeconds()));

        objectMapper.writeValue(response.getWriter(), errorResponse);
    }
}
