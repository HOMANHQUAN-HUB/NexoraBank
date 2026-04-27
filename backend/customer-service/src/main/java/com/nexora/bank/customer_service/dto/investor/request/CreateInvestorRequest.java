package com.nexora.bank.customer_service.dto.investor.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record CreateInvestorRequest(

        // ── Product / Account ───────────────────────────────
        @NotNull(message = "Product ID is required")
        Long productId,

        @NotNull(message = "Start date is required")
        LocalDate startDate,

        // ── Personal ────────────────────────────────────────
        String title,   // optional

        @NotBlank(message = "Given name is required")
        @Size(max = 50)
        String givenName,

        @NotBlank(message = "Surname is required")
        @Size(max = 50)
        String surname,

        @NotNull(message = "Gender is required")
        String gender,

        @NotNull(message = "Date of birth is required")
        LocalDate dateOfBirth,

        @Min(value = 50, message = "Retirement age must be at least 50")
        @Max(value = 99, message = "Retirement age must be at most 99")
        int retirementAge,

        @NotBlank(message = "Tax file number is required")
        @Pattern(regexp = "^\\d{8,9}$", message = "TFN must be 8 or 9 numeric digits")
        String taxFileNumber,

        // ── Contact ─────────────────────────────────────────
        @Email(message = "Invalid email format")
        String email,

        String primaryPhone,

        @NotBlank(message = "Preferred contact method is required")
        String preferredContactMethod,

        String mobile,

        String secondaryPhone,

        @NotBlank(message = "Next best contact method is required")
        String nextBestContactMethod,

        // ── Address ─────────────────────────────────────────
        @NotBlank(message = "Street number is required")
        String streetNumber,

        @NotBlank(message = "Street name 1 is required")
        String streetName1,

        String streetName2,

        String propertyName,

        @NotBlank(message = "Town/City is required")
        String townCity,

        @NotBlank(message = "District is required")
        String district,

        @NotBlank(message = "Post code is required")
        @Size(min = 4, max = 25, message = "Post code must be 4-25 characters")
        String postCode,

        // ── Investments (optional) ──────────────────────────
        List<@Valid InvestmentAllocationRequest> investments
) {}