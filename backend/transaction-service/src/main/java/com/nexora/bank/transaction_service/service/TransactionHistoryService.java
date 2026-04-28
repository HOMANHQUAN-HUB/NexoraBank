package com.nexora.bank.transaction_service.service;

import com.nexora.bank.transaction_service.dto.transfer.request.CreateTransferDetailRequestDto;
import com.nexora.bank.transaction_service.dto.transfer.response.TransferDetailResponseDto;

public interface TransactionHistoryService {

    TransferDetailResponseDto create(CreateTransferDetailRequestDto requestDto);
}
