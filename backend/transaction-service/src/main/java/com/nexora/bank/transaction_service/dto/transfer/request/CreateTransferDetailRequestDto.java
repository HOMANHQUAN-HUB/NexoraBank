package com.nexora.bank.transaction_service.dto.transfer.request;

import com.nexora.bank.transaction_service.enums.transfer.Currency;
import com.nexora.bank.transaction_service.enums.transfer.TransferStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CreateTransferDetailRequestDto(
        Long fromId,
        Long toId,
        BigDecimal amount,
        BigDecimal fromBalance,
        BigDecimal toBalance,
        TransferStatus transferStatus,
        Currency currency,
        LocalDateTime createdAt
) {
}
