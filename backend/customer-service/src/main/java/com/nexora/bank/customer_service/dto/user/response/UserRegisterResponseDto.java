package com.nexora.bank.customer_service.dto.user.response;

import lombok.Builder;

@Builder
public record UserRegisterResponseDto(
        String message,
        String username,
        String email
) {
}
