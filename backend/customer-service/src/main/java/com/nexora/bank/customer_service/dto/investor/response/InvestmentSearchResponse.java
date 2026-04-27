package com.nexora.bank.customer_service.dto.investor.response;

public record InvestmentSearchResponse(
        Long investmentId,
        String investmentName,
        String shortCode,
        String displayLabel   // "InvestmentName (investmentId)"
) {}