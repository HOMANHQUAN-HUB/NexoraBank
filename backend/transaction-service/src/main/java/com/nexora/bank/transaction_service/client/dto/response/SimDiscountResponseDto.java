package com.nexora.bank.transaction_service.client.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SimDiscountResponseDto(
        BigDecimal discountPercent,
        BigDecimal maxDiscountAmount,
        LocalDateTime startedAt,
        LocalDateTime endedAt
) {
}
