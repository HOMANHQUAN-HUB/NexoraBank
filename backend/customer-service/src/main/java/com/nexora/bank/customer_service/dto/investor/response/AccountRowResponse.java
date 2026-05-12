package com.nexora.bank.customer_service.dto.investor.response;

import java.math.BigDecimal;

public record AccountRowResponse(
        Long accountId,
        String product,             // product name
        String productFullLabel,    // "Fund / Group / ProductName"
        String productType,         // ProductType.name()
        String status,
        BigDecimal balance,         // hardcoded 0
        BigDecimal uncollectedCharges, // hardcoded 0
        String adviser              // hardcoded
) {}