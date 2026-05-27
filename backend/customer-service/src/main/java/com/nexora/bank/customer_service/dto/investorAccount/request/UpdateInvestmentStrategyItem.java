package com.nexora.bank.customer_service.dto.investorAccount.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record UpdateInvestmentStrategyItem(
        @NotNull Long id,
        @NotNull @DecimalMin("0") @DecimalMax("100") BigDecimal strategy
) {}