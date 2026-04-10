package com.nexora.bank.product_service.dto.discount.sim.response;

import com.nexora.bank.product_service.enums.DiscountStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SimDiscountResponseDto(
        Long id,
        Long simId,
        String name,
        String description,
        BigDecimal discountPercent,
        BigDecimal maxDiscountAmount,
        LocalDateTime startedAt,
        LocalDateTime endedAt,
        DiscountStatus discountStatus
) {
}
