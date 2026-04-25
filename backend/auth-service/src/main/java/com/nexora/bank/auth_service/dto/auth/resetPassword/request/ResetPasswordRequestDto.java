package com.nexora.bank.auth_service.dto.auth.resetPassword.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(
        name = "Reset Password Request",
        description = "Payload to reset password",
        requiredProperties = {
                "email", "newPassword"
        }
)
public record ResetPasswordRequestDto(
        @Schema(
                description = "Email",
                example = "user123@email.com"
        )
        @NotBlank(message = "Email is required")
        String email,

        @Schema(
                description = "New password",
                example = "password123"
        )
        @Size(min = 8, message = "Password must contains at least 8 characters")
        @Pattern(
                regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$",
                message = "Password must contain at least one letter and one number"
        )
        @NotBlank(message = "New password is required")
        String newPassword
) {
}
