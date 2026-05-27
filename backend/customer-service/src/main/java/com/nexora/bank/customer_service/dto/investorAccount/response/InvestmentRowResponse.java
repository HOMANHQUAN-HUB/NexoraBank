package com.nexora.bank.customer_service.dto.investorAccount.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record InvestmentRowResponse(
        Long id,
        String name,
        BigDecimal strategy,
        BigDecimal balance,
        BigDecimal units,
        BigDecimal price,
        LocalDate priceDate
) {}