package com.nexora.bank.product_service.dto.sim.request;

import com.nexora.bank.product_service.enums.Carrier;
import com.nexora.bank.product_service.enums.Type;

import java.math.BigDecimal;

public record UpdateSimRequestDto(
        String simNumber,
        String serialNumber,
        Carrier carrier,
        Type type,
        BigDecimal price
) {
}
