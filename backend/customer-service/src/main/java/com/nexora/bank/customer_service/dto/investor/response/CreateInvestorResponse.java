package com.nexora.bank.customer_service.dto.investor.response;

public record CreateInvestorResponse(
        Long investorId,
        Long investorAccountId,
        String message
) {}