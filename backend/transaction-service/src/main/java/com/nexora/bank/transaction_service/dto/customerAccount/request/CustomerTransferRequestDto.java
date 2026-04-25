package com.nexora.bank.transaction_service.dto.customerAccount.request;

import java.math.BigDecimal;

public record CustomerTransferRequestDto(
        Long toUserId,
        BigDecimal amount
) {
}
