package com.nexora.bank.transaction_service.service.helper;

import com.nexora.bank.transaction_service.client.dto.sim.response.SimDiscountResponseDto;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Component
public class CalculationHelper {

    /**
     * Flow:
     * 1. Get discount info. If null, return unit price.
     * 2. Check validation of discount. If it hasn't started or already expired, return unit price.
     * 3. Calculate current discount amount: (unitPrice * discountPercent / 100).
     *    Then calculate actual discount amount by comparing the minimum between currentDiscountAmount and maxDiscountAmount.
     * 4. Return final price by unit price subtracting actual discount amount.
     *
     * @param unitPrice
     * @param responseDto
     * @return
     */
    public BigDecimal calculateFinalPrice(
            BigDecimal unitPrice,
            BigDecimal discountPercent,
            BigDecimal maxDiscountAmount,
            SimDiscountResponseDto responseDto) {
        if (responseDto == null) return unitPrice;

        LocalDateTime currentDateTime = LocalDateTime.now();

        if (currentDateTime.isBefore(responseDto.startedAt()) || currentDateTime.isAfter(responseDto.endedAt())) {
            return unitPrice;
        }

        BigDecimal currentDiscountAmount = unitPrice.multiply(discountPercent).divide(BigDecimal.valueOf(100), RoundingMode.HALF_UP);
        BigDecimal actualDiscountAmount = currentDiscountAmount.min(maxDiscountAmount);

        return unitPrice.subtract(actualDiscountAmount);
    }
}
