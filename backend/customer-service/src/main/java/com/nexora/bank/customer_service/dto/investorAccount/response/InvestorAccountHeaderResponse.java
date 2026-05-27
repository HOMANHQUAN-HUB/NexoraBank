package com.nexora.bank.customer_service.dto.investorAccount.response;

import java.math.BigDecimal;

public record InvestorAccountHeaderResponse(
        Long investorAccountId,
        Long investorId,
        String investorTitle,
        String investorGivenName,
        String investorSurname,
        String productName,
        BigDecimal totalBalance,
        String currency,
        String status
) {}
