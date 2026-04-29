package com.nexora.bank.transaction_service.dto.customerAccount.response;

import com.nexora.bank.transaction_service.enums.transfer.Currency;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record CustomerAccountResponse(
        String message,
        Long toId,
        BigDecimal amount,
        Currency currency
) {
}
