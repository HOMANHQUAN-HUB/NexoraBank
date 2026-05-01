package com.nexora.bank.customer_service.dto.user.response;

import com.nexora.bank.customer_service.enums.common.Gender;
import com.nexora.bank.customer_service.enums.user.Role;
import com.nexora.bank.customer_service.enums.user.UserStatus;
import lombok.Builder;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Builder
public record UserDashboardResponseDto(
        String givenName,
        String surname,
        LocalDate dateOfBirth,
        String phone,
        String address,
        Gender gender,
        String username,
        String email,
        UserStatus userStatus,
        Role role,
        LocalDateTime lastLogin
) {
}
