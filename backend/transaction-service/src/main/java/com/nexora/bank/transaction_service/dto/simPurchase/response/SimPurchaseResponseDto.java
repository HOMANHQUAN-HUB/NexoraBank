package com.nexora.bank.transaction_service.dto.simPurchase.response;

import com.nexora.bank.transaction_service.enums.Carrier;
import com.nexora.bank.transaction_service.enums.transfer.TransferStatus;
import com.nexora.bank.transaction_service.enums.Type;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record SimPurchaseResponseDto(
        String simNumber,
        String serialNumber,
        Carrier carrier,
        Type type,
        BigDecimal unitPrice,
        BigDecimal discountPercent,
        BigDecimal maxDiscountAmount,
        BigDecimal finalAmount,
        TransferStatus transferStatus
) {
}
