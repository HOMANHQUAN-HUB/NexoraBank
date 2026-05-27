package com.nexora.bank.customer_service.dto.investorAccount.response;

import java.time.LocalDate;

public record InvestorAccountDetailResponse(
        Long fundId,
        String fundName,
        Long productId,
        String productName,
        Long productGroupId,
        String productGroupName,
        LocalDate creationDate,
        LocalDate startDate
) {}