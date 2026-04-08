package com.nexora.bank.product_service.dto.sim.response;

import com.nexora.bank.product_service.enums.Carrier;
import com.nexora.bank.product_service.enums.SimStatus;
import com.nexora.bank.product_service.enums.Type;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
public record SimResponseDto(
        Long id,
        String simNumber,
        String serialNumber,
        Carrier carrier,
        SimStatus simStatus,
        Type type,
        BigDecimal price,
        BigDecimal discountPercent,
        BigDecimal maxDiscountAmount,
        LocalDateTime startedAt,
        LocalDateTime endedAt
) {
}
