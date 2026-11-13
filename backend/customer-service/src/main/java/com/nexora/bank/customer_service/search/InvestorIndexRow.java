package com.nexora.bank.customer_service.search;

import java.time.LocalDate;
import java.util.List;

public record InvestorIndexRow(
        Long investorId,
        String givenName,
        String surname,
        String status,
        LocalDate dateOfBirth,
        String email,
        String postCode,
        List<Long> accountIds,
        boolean hasActiveAccount
) {}
