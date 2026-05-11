package com.nexora.bank.auth_service.dto.auth.refreshToken.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Schema(
        name = "Refresh Token Request",
        description = "Payload to refresh JWT token",
        requiredProperties = {
                "refreshToken"
        }
)
@Builder
public record RefreshTokenRequestDto(
        @Schema(description = "JWT refresh token", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
        @NotBlank
        String refreshToken
) {}

