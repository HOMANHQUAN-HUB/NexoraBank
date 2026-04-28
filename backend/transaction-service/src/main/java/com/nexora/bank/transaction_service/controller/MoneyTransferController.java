package com.nexora.bank.transaction_service.controller;

import com.nexora.bank.transaction_service.dto.customerAccount.request.CustomerTransferRequestDto;
import com.nexora.bank.transaction_service.dto.customerAccount.response.CustomerAccountResponse;
import com.nexora.bank.transaction_service.service.MoneyTransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Transaction", description = "Transaction management APIs")
@RestController
@RequestMapping("/api/v1/transaction/transfer")
@RequiredArgsConstructor
@Validated
public class MoneyTransferController {

    private final MoneyTransferService moneyTransferService;

    @Operation(summary = "Get all purchases of current customer with pagination")
    @PostMapping("/transfer")
    @PreAuthorize("hasRole('CUSTOMER')")
    public CustomerAccountResponse transfer(
            @RequestBody CustomerTransferRequestDto requestDto,
            @AuthenticationPrincipal(expression = "id") Long fromUserId
    ) {
        return moneyTransferService.transfer(requestDto, fromUserId);
    }
}
