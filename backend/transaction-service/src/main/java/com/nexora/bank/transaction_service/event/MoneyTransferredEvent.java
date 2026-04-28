package com.nexora.bank.transaction_service.event;

import com.nexora.bank.transaction_service.enums.transfer.Currency;

import java.math.BigDecimal;

public record MoneyTransferredEvent(
        Long fromUserId,
        Long toUserId,
        BigDecimal amount,
        Currency currency
) {}