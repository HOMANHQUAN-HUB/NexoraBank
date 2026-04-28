package com.nexora.bank.transaction_service.dto.customerAccount.request;

import com.nexora.bank.transaction_service.enums.transfer.Currency;

import java.math.BigDecimal;

public record CustomerTransferRequestDto(
        Long toUserId,
        BigDecimal amount,
        Currency currency
) {
}
