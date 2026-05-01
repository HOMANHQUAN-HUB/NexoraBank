package com.nexora.bank.customer_service.client.dto.user.response;

import com.nexora.bank.customer_service.enums.user.Role;
import com.nexora.bank.customer_service.enums.user.UserStatus;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record UserInfoResponseDto(
        Long id,
        String username,
        String email,
        UserStatus userStatus,
        Role role,
        LocalDateTime lastLogin
) {
}
