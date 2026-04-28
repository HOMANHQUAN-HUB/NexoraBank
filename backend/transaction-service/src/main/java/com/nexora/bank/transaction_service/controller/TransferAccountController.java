package com.nexora.bank.transaction_service.controller;

import com.nexora.bank.transaction_service.service.TransferAccountService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Transaction account", description = "Transaction account management APIs")
@RestController
@RequestMapping("/api/v1/transaction/account")
@RequiredArgsConstructor
@Validated
public class TransferAccountController {

    private final TransferAccountService transferAccountService;
}
