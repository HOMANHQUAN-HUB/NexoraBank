package com.nexora.bank.transaction_service.service.impl;

import com.nexora.bank.transaction_service.dto.transfer.request.CreateTransferDetailRequestDto;
import com.nexora.bank.transaction_service.dto.transfer.response.TransferDetailResponseDto;
import com.nexora.bank.transaction_service.entity.transfer.TransferDetail;
import com.nexora.bank.transaction_service.mapper.transfer.TransferDetailMapper;
import com.nexora.bank.transaction_service.service.TransactionHistoryService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionHistoryServiceImpl implements TransactionHistoryService {

    private final TransferDetailMapper transferDetailMapper;

    @Override
    @Transactional
    public TransferDetailResponseDto create(CreateTransferDetailRequestDto requestDto) {
        TransferDetail newTransferDetail = transferDetailMapper.toEntity(requestDto);


    }0
}
