package com.nexora.bank.customer_service.dto.investorAccount.request;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record UpdateAccountDetailRequest(
        @NotNull LocalDate startDate
) {}
