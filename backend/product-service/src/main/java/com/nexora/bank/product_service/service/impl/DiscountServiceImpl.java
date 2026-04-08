package com.nexora.bank.product_service.service.impl;

import com.nexora.bank.product_service.dto.discount.sim.response.SimDiscountResponseDto;
import com.nexora.bank.product_service.entity.discount.SimDiscount;
import com.nexora.bank.product_service.exception.ResourceNotFoundException;
import com.nexora.bank.product_service.mapper.DiscountMapper;
import com.nexora.bank.product_service.repository.discount.SimDiscountRepository;
import com.nexora.bank.product_service.service.DiscountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class DiscountServiceImpl implements DiscountService {

    private final SimDiscountRepository simDiscountRepository;
    private final DiscountMapper discountMapper;

    private SimDiscount findBySimNumber(String simNumber) {
        return simDiscountRepository.findBySimSimNumber(simNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Sim discount not found with this number: " + simNumber));
    }

    @Override
    public SimDiscountResponseDto getBySimNumber(String simNumber) {
        return discountMapper.toDto(findBySimNumber(simNumber));
    }
}
