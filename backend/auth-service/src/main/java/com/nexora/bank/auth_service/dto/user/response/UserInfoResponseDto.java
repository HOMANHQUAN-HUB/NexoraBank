package com.nexora.bank.auth_service.dto.user.response;

import com.nexora.bank.auth_service.enums.user.Role;
import com.nexora.bank.auth_service.enums.user.UserStatus;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record UserInfoResponseDto(
        String username,
        String email,
        UserStatus userStatus,
        Role role,
        LocalDateTime lastLogin
) {
}
