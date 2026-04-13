package com.nexora.bank.customer_service.dto.investor.response;

import lombok.Builder;

import java.time.LocalDate;

@Builder
public record InvestorResponseDto(
        Long id,
        String fullName,
        String givenName,
        String surname,
        String status,
        LocalDate dateOfBirth,
        String email,
        String postCode,
        Long activeAccountCount
) {}