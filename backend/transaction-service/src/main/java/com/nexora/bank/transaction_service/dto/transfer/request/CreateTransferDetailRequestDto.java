package com.nexora.bank.transaction_service.dto.transfer.request;

import com.nexora.bank.transaction_service.enums.transfer.Currency;
import com.nexora.bank.transaction_service.enums.transfer.TransferStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CreateTransferDetailRequestDto(
        Long fromUserId,
        Long toUserId,
        BigDecimal amount,
        Currency currency
) {
}
