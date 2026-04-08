package com.nexora.bank.transaction_service.service;

import com.nexora.bank.transaction_service.dto.common.PageResponse;
import com.nexora.bank.transaction_service.dto.purchase.response.PurchaseResponseDto;
import com.nexora.bank.transaction_service.dto.simPurchase.request.SimPurchaseRequestDto;
import com.nexora.bank.transaction_service.dto.simPurchase.response.SimPurchaseResponseDto;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface TransactionService {

    List<PurchaseResponseDto> getAll();
    PageResponse<PurchaseResponseDto> getUserPageById(Pageable pageable, Long userId);
    PageResponse<PurchaseResponseDto> getMyPage(Pageable pageable, Long userId);
    SimPurchaseResponseDto createSimPurchase(SimPurchaseRequestDto requestDto, Long userId);
}
