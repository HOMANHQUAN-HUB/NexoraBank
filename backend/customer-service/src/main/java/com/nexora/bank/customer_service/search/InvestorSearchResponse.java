package com.nexora.bank.customer_service.search;

import java.time.LocalDate;
import java.util.List;

public record InvestorSearchResponse(
        Long investorId,
        String fullName,
        String status,
        LocalDate dateOfBirth,
        String email,
        String postCode,
        List<Long> accountIds
) {
    public static InvestorSearchResponse from(
            com.nexora.bank.customer_service.document.InvestorDocument doc
    ) {
        return new InvestorSearchResponse(
                doc.getInvestorId(),
                doc.getFullName(),
                doc.getStatus(),
                doc.getDateOfBirth(),
                doc.getEmail(),
                doc.getPostCode(),
                doc.getAccountIds()
        );
    }
}