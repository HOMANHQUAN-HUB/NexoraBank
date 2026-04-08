package com.nexora.bank.product_service.projection;

import com.nexora.bank.product_service.enums.Carrier;
import com.nexora.bank.product_service.enums.SimStatus;
import com.nexora.bank.product_service.enums.Type;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface SimProjection {
    Long getId();
    String getSimNumber();
    String getSerialNumber();
    Carrier getCarrier();
    SimStatus getStatus();
    Type getType();
    BigDecimal getPrice();
    BigDecimal getDiscountPercent();
    BigDecimal getMaxDiscountAmount();
    LocalDateTime getStartedAt();
    LocalDateTime getEndedAt();
}
