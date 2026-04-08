package com.nexora.bank.product_service.service;

import com.nexora.bank.product_service.dto.discount.sim.response.SimDiscountResponseDto;

public interface DiscountService {

    SimDiscountResponseDto getBySimNumber(String simNumber);
}
