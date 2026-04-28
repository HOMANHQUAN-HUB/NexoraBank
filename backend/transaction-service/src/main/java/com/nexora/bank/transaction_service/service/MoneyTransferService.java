package com.nexora.bank.transaction_service.service;

import com.nexora.bank.transaction_service.dto.customerAccount.request.CustomerTransferRequestDto;
import com.nexora.bank.transaction_service.dto.customerAccount.response.CustomerAccountResponse;

public interface MoneyTransferService {

    CustomerAccountResponse transfer(CustomerTransferRequestDto requestDto, Long fromUserId);
}
