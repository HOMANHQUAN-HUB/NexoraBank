package com.nexora.bank.customer_service.dto.investor.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateInvestorRequest(

        String title,

        @NotBlank(message = "Given name is required")
        String givenName,

        @NotBlank(message = "Surname is required")
        String surname,

        @NotBlank(message = "Gender is required")
        String gender,

        @NotNull(message = "Date of birth is required")
        LocalDate dateOfBirth,

        @NotNull(message = "Retirement age is required")
        Integer retirementAge,

        @NotBlank(message = "Tax file number is required")
        @Pattern(regexp = "^\\d{8,9}$", message = "TFN must be 8 or 9 numeric digits")
        String taxFileNumber,

        String email,
        String primaryPhone,
        String mobile,
        String secondaryPhone,

        @NotBlank(message = "Preferred contact method is required")
        String preferredContactMethod,

        @NotBlank(message = "Next best contact method is required")
        String nextBestContactMethod,

        // Address fields — no country column
        @NotBlank(message = "Street number is required")
        String streetNumber,

        String propertyName,

        @NotBlank(message = "Street name 1 is required")
        String streetName1,

        String streetName2,

        @NotBlank(message = "City is required")
        String city,              // maps to investor_address.city

        @NotBlank(message = "District is required")
        String district,

        @NotBlank(message = "Post code is required")
        @Size(min = 4, max = 25, message = "Post code must be between 4 and 25 characters")
        String postCode
) {}