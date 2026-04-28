package com.nexora.bank.transaction_service.client.dto.sim.response;

import com.nexora.bank.transaction_service.enums.product.Carrier;
import com.nexora.bank.transaction_service.enums.product.Type;

import java.math.BigDecimal;

public record SimResponseDto(
        Long id,
        String simNumber,
        String serialNumber,
        Carrier carrier,
        Type type,
        BigDecimal price
) {
}
