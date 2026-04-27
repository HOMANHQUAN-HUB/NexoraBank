package com.nexora.bank.customer_service.dto.investor.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record InvestmentAllocationRequest(

        @NotNull(message = "Investment ID is required")
        Long investmentId,

        @NotNull(message = "Strategy percentage is required")
        @DecimalMin(value = "0.000001", message = "Strategy must be greater than 0")
        @DecimalMax(value = "100.000000", message = "Strategy cannot exceed 100")
        @Digits(integer = 3, fraction = 6, message = "Strategy must have at most 6 decimal places")
        BigDecimal strategyPct
) {}
