package com.nexora.bank.auth_service.dto.auth.login.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.nexora.bank.auth_service.enums.user.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDateTime;

@Schema(
        name = "Login Response",
        description = "Payload for login response",
        requiredProperties = {
                "id", "accessToken", "refreshToken", "username", "lastLogin"
        }
)
@Builder
public record LoginResponseDto(
        @Schema(description = "User ID", example = "1")
        Long id,

        @Schema(description = "JWT access token", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
        String accessToken,

        @Schema(description = "JWT refresh token", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
        String refreshToken,

        @Schema(description = "Username", example = "user123")
        String username,

        @Schema(description = "Date time of last login", example = "2026-03-17 16:34:32")
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime lastLogin,

        @Schema(description = "Role of user logging in", example = "CUSTOMER")
        Role role
) {
}
