package com.nexora.bank.customer_service.dto.investor.request;

import com.nexora.bank.customer_service.enums.common.Status;

import java.time.LocalDate;

public record InvestorSearchRequestDto(
        Long investorId,
        String investorName,
        Status status,
        Long accountId,
        LocalDate dobFrom,
        LocalDate dobTo,
        String email,
        String postCode,
        boolean activeOnly
) {}