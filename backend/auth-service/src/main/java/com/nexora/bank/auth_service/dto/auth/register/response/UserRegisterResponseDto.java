package com.nexora.bank.auth_service.dto.auth.register.response;

import lombok.Builder;

@Builder
public record UserRegisterResponseDto(
        String message,
        String username,
        String email
) {
}
