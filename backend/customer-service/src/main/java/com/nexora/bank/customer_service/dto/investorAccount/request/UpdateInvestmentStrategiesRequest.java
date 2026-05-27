package com.nexora.bank.customer_service.dto.investorAccount.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record UpdateInvestmentStrategiesRequest(
        @NotNull @NotEmpty List<UpdateInvestmentStrategyItem> investments
) {}