package com.nexora.bank.auth_service.dto.auth.register.response;

import com.nexora.bank.auth_service.enums.Role;
import com.nexora.bank.auth_service.enums.UserStatus;
import lombok.Builder;

@Builder
public record UserRegisterResponseDto(
        String message,
        String username,
        String email,
        Role role,
        UserStatus userStatus
) {
}
