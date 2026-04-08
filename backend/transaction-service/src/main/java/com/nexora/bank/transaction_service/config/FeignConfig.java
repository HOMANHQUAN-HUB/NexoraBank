package com.nexora.bank.transaction_service.config;

import feign.RequestInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Configuration
@Getter
@Setter
public class FeignConfig {

    @Value("${gateway.secret}")
    private String gatewaySecret;

    @Bean
    public RequestInterceptor requestInterceptor() {
        return requestTemplate -> {
            // Forward JWT
            ServletRequestAttributes attributes = (ServletRequestAttributes)
                    RequestContextHolder.getRequestAttributes();

            if (attributes != null) {
                String authHeader = attributes.getRequest().getHeader("Authorization");
                if (authHeader != null) {
                    requestTemplate.header("Authorization", authHeader);
                }

                // Forward các X-User-* headers từ gateway
                HttpServletRequest request = attributes.getRequest();
                String userId = request.getHeader("X-User-Id");
                String username = request.getHeader("X-User-Name");
                String role = request.getHeader("X-User-Role");

                if (userId != null) requestTemplate.header("X-User-Id", userId);
                if (username != null) requestTemplate.header("X-User-Name", username);
                if (role != null) requestTemplate.header("X-User-Role", role);
            }

            // Thêm Gateway secret
            requestTemplate.header("X-Gateway-Secret", gatewaySecret);
        };
    }
}
