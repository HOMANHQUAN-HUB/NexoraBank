package com.nexora.bank.customer_service.dto.investor.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record InvestorDetailResponse(
        Long investorId,
        String title,
        String givenName,
        String surname,
        String gender,
        LocalDate dateOfBirth,
        Integer retirementAge,
        String taxFileNumber,
        String email,
        String primaryPhone,
        String mobile,
        String secondaryPhone,
        String preferredContactMethod,
        String nextBestContactMethod,
        // Address — no country column in DB
        String streetNumber,
        String propertyName,
        String streetName1,
        String streetName2,
        String city,          // maps to investor_address.city
        String district,
        String postCode,
        String status,
        BigDecimal totalBalance,
        String currency
) {}