package com.nexora.bank.auth_service.dto.auth.account.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record CreateAccountRequestDto(
        @NotBlank(message = "Username is required")
        @Size(max = 50, message = "Username must not exceed 50 characters")
        @Pattern(
                regexp = "^[a-zA-Z0-9._-]+$",
                message = "Username only allows letters, digits, dot, underscore, and hyphen"
        )
        String username,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 100, message = "Password must not exceed 100 characters")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^\\w\\s]).{8,100}$",
                message = "Password must have lowercase, uppercase, digit and special character, length 8–100"
        )
        String password,

        @NotBlank(message = "Email is required")
        @Size(max = 50, message = "Email must not exceed 50 characters")
        @Email(message = "Email is invalid")
        String email,

        Long userProfileId
) {}