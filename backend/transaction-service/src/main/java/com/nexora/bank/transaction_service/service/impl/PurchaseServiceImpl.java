package com.nexora.bank.transaction_service.service.impl;

import com.nexora.bank.transaction_service.client.ProductServiceClient;
import com.nexora.bank.transaction_service.client.dto.sim.response.SimDiscountResponseDto;
import com.nexora.bank.transaction_service.client.dto.sim.response.SimResponseDto;
import com.nexora.bank.transaction_service.dto.common.PageResponse;
import com.nexora.bank.transaction_service.dto.purchase.response.PurchaseResponseDto;
import com.nexora.bank.transaction_service.dto.simPurchase.request.SimPurchaseRequestDto;
import com.nexora.bank.transaction_service.dto.simPurchase.response.SimPurchaseResponseDto;
import com.nexora.bank.transaction_service.entity.product.Purchase;
import com.nexora.bank.transaction_service.entity.product.SimPurchase;
import com.nexora.bank.transaction_service.enums.transfer.TransferStatus;
import com.nexora.bank.transaction_service.exception.ResourceNotFoundException;
import com.nexora.bank.transaction_service.mapper.product.PurchaseMapper;
import com.nexora.bank.transaction_service.mapper.product.SimPurchaseMapper;
import com.nexora.bank.transaction_service.repository.PurchaseRepository;
import com.nexora.bank.transaction_service.repository.SimPurchaseRepository;
import com.nexora.bank.transaction_service.service.PurchaseService;
import com.nexora.bank.transaction_service.service.helper.CalculationHelper;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PurchaseServiceImpl implements PurchaseService {

    private final PurchaseRepository purchaseRepository;
    private final SimPurchaseRepository simPurchaseRepository;
    private final PurchaseMapper purchaseMapper;
    private final SimPurchaseMapper simPurchaseMapper;
    private final CalculationHelper calculationHelper;
    private final ProductServiceClient productServiceClient;

    private SimDiscountResponseDto fetchSimDiscount(String simNumber) {
        try {
            return productServiceClient.getSimDiscountDetail(simNumber);
        } catch (FeignException.NotFound e) {
            return null;
        }
    }

    private SimResponseDto fetchSimNumber(String simNumber) {
        try {
            return productServiceClient.getBySimNumber(simNumber);
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException(e.getMessage());
        }
    }

    @Override
    //@Cacheable(value = "allSimPurchases", key = "'all'")
    @Transactional(readOnly = true)
    public List<PurchaseResponseDto> getAll() {
        //return purchaseMapper.projectionToDtoList(purchaseRepository.findTop100SimPurchaseProjections());
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PurchaseResponseDto> getUserPageById(Pageable pageable, Long userId) {
        /*
        return PageResponse.from(purchaseRepository
                .findSimPurchaseProjectionPage(pageable, userId)
                .map(purchaseMapper::projectionToDto)
        );

         */
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PurchaseResponseDto> getMyPage(Pageable pageable, Long userId) {
        /*
        return PageResponse.from(purchaseRepository
                .findSimPurchaseProjectionPageForCustomer(pageable, userId)
                .map(purchaseMapper::projectionToDto)
        );

         */
        return null;
    }

    @Override
    @Transactional
    public SimPurchaseResponseDto createSimPurchase(SimPurchaseRequestDto requestDto, Long userId) {
        SimResponseDto simResponseDto = fetchSimNumber(requestDto.simNumber());
        SimDiscountResponseDto simDiscountResponseDto = fetchSimDiscount(requestDto.simNumber());

        BigDecimal unitPrice = simResponseDto.price();
        BigDecimal discountPercent = Optional.ofNullable(simDiscountResponseDto)
                .map(SimDiscountResponseDto::discountPercent)
                .orElse(BigDecimal.ZERO);
        BigDecimal maxDiscountAmount = Optional.ofNullable(simDiscountResponseDto)
                .map(SimDiscountResponseDto::maxDiscountAmount)
                .orElse(BigDecimal.ZERO);
        BigDecimal finalAmount = calculationHelper.calculateFinalPrice(unitPrice, discountPercent, maxDiscountAmount, simDiscountResponseDto);

        Purchase newPurchase = purchaseMapper.toPurchaseEntity(
                userId,
                unitPrice,
                discountPercent,
                maxDiscountAmount,
                finalAmount
        );
        purchaseRepository.save(newPurchase);

        SimPurchase newSimPurchase = simPurchaseMapper.toSimPurchaseEntity(
                simResponseDto.simNumber(),
                simResponseDto.serialNumber(),
                simResponseDto.carrier(),
                simResponseDto.type(),
                newPurchase
        );
        simPurchaseRepository.save(newSimPurchase);

        return SimPurchaseResponseDto.builder()
                .simNumber(simResponseDto.simNumber())
                .serialNumber(simResponseDto.serialNumber())
                .carrier(simResponseDto.carrier())
                .type(simResponseDto.type())
                .unitPrice(unitPrice)
                .discountPercent(discountPercent)
                .maxDiscountAmount(maxDiscountAmount)
                .finalAmount(finalAmount)
                .transferStatus(TransferStatus.SUCCESSFUL)
                .build();
    }
}
