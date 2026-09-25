package com.nexora.bank.customer_service.dto.investor.response;

public record OnboardInvestorsResponse(
        Long jobExecutionId,
        String status,
        String sourceFile
) {
}
