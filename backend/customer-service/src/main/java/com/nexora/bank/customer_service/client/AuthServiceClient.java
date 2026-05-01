package com.nexora.bank.customer_service.client;

import com.nexora.bank.customer_service.client.dto.user.request.CreateAccountRequestDto;
import com.nexora.bank.customer_service.client.dto.user.response.UserInfoResponseDto;
import com.nexora.bank.customer_service.config.FeignConfig;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(
        name = "auth-service",
        url = "${service.auth.url}",
        configuration = FeignConfig.class
)
public interface AuthServiceClient {

    @GetMapping("/api/v1/auth/account")
    UserInfoResponseDto getUserInfo(@RequestHeader("X-User-Id") Long userId);

    @PostMapping("/api/v1/auth/account/register")
    void registerUser(@RequestBody @Valid CreateAccountRequestDto requestDto);
}