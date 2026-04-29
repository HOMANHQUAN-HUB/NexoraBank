package com.nexora.bank.transaction_service.dto.transfer.response;

import com.nexora.bank.transaction_service.enums.transfer.Currency;
import com.nexora.bank.transaction_service.enums.transfer.TransferStatus;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
public record TransferDetailResponseDto(
        Long fromId,
        Long toId,
        BigDecimal amount,
        Currency currency,
        TransferStatus transferStatus,
        LocalDateTime createdAt
) {
}
