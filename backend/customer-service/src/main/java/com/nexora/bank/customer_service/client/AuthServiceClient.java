package com.nexora.bank.customer_service.client;

import com.nexora.bank.customer_service.client.dto.user.request.CreateAccountRequestDto;
import com.nexora.bank.customer_service.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "auth-service",
        url = "${service.auth.url}",
        configuration = FeignConfig.class
)
public interface AuthServiceClient {

    @PostMapping("/api/v1/auth/account/register")
    void registerUser(@RequestBody CreateAccountRequestDto requestDto);
}