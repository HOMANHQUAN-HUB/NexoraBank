package com.nexora.bank.customer_service.dto.auth.register.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.nexora.bank.customer_service.enums.common.Gender;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.time.LocalDate;

@Builder
public record UserRegisterRequestDto(
        @NotBlank(message = "Given name is required")
        @Size(max = 50, message = "Given name must not exceed 50 characters")
        String givenName,

        @NotBlank(message = "Surname is required")
        @Size(max = 50, message = "Surname must not exceed 50 characters")
        String surname,

        @NotBlank(message = "Username is required")
        @Size(max = 50, message = "Username must not exceed 50 characters")
        @Pattern(
                regexp = "^[a-zA-Z0-9._-]+$",
                message = "Username only allows letters, digits, dot, underscore, and hyphen"
        )
        String username,

        @NotNull(message = "Date of birth is required")
        @Past(message = "Date of birth must be in the past")
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate dateOfBirth,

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

        @NotBlank(message = "Phone is required")
        @Size(max = 15, message = "Phone must not exceed 15 characters")
        @Pattern(
                regexp = "^\\d{10}$",
                message = "Phone must be exactly 10 digits"
        )
        String phone,

        @NotNull(message = "Gender is required")
        Gender gender,

        String address
) {
}
