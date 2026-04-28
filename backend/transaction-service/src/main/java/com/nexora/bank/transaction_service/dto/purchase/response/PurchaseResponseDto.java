package com.nexora.bank.transaction_service.dto.purchase.response;

import com.nexora.bank.transaction_service.enums.transfer.TransferStatus;
import lombok.Builder;

import java.math.BigDecimal;
import java.util.UUID;

@Builder
public record PurchaseResponseDto(
        UUID id,
        Long customerId,
        BigDecimal unitPrice,
        BigDecimal discountPercent,
        BigDecimal finalAmount,
        TransferStatus transferStatus
) {
}
