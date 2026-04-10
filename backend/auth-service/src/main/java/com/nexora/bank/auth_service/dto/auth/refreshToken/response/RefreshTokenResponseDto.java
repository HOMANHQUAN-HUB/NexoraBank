package com.nexora.bank.auth_service.dto.auth.refreshToken.response;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Schema(
        name = "Refresh Token Response",
        description = "Payload for refresh JWT token response",
        requiredProperties = {
                "accessToken"
        }
)
@Builder
public record RefreshTokenResponseDto(
        @NotBlank
        String accessToken
) {
}

