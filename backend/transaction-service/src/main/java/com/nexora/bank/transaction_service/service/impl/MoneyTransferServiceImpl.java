package com.nexora.bank.transaction_service.service.impl;

import com.nexora.bank.transaction_service.dto.customerAccount.request.CustomerTransferRequestDto;
import com.nexora.bank.transaction_service.dto.customerAccount.response.CustomerAccountResponse;
import com.nexora.bank.transaction_service.service.MoneyTransferService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MoneyTransferServiceImpl implements MoneyTransferService {

    @Override
    public CustomerAccountResponse transfer(CustomerTransferRequestDto requestDto, Long userId) {
        Long fromUserId = userId;


    }
}
