package com.nexora.bank.customer_service.dto.auth.register.response;

import lombok.Builder;

@Builder
public record UserRegisterResponseDto(
        String message,
        String username,
        String email
) {
}
