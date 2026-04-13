package com.nexora.bank.customer_service.dto.investor.request;

import java.time.LocalDate;

public record InvestorSearchRequestDto(
        Long investorId,
        String investorName,
        String status,
        Long accountId,
        LocalDate dobFrom,
        LocalDate dobTo,
        String email,
        String postCode,
        boolean activeOnly
) {}