package com.nexora.bank.transaction_service.service.impl;

import com.nexora.bank.transaction_service.dto.transfer.request.CreateTransferDetailRequestDto;
import com.nexora.bank.transaction_service.dto.transfer.response.TransferDetailResponseDto;
import com.nexora.bank.transaction_service.entity.transfer.TransferDetail;
import com.nexora.bank.transaction_service.enums.transfer.TransferStatus;
import com.nexora.bank.transaction_service.mapper.transfer.TransferDetailMapper;
import com.nexora.bank.transaction_service.repository.transfer.TransferDetailRepository;
import com.nexora.bank.transaction_service.service.TransactionHistoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionHistoryServiceImpl implements TransactionHistoryService {

    private final TransferDetailMapper transferDetailMapper;
    private final TransferDetailRepository transferDetailRepository;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public TransferDetailResponseDto create(CreateTransferDetailRequestDto requestDto, TransferStatus transferStatus) {
        TransferDetail newTransferDetail = transferDetailMapper.toEntity(requestDto);
        newTransferDetail.setTransferStatus(transferStatus);

        transferDetailRepository.save(newTransferDetail);

        return TransferDetailResponseDto.builder()
                .fromId(requestDto.fromId())
                .toId(requestDto.toId())
                .amount(requestDto.amount())
                .currency(requestDto.currency())
                .transferStatus(newTransferDetail.getTransferStatus())
                .createdAt(newTransferDetail.getCreatedAt())
                .build();
    }
}
