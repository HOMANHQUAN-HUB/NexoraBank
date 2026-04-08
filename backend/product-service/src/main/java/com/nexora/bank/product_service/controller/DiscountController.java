package com.nexora.bank.product_service.controller;

import com.nexora.bank.product_service.annotations.swagger.crud.GetByIdApiResponse;
import com.nexora.bank.product_service.dto.discount.sim.response.SimDiscountResponseDto;
import com.nexora.bank.product_service.dto.sim.response.SimResponseDto;
import com.nexora.bank.product_service.service.DiscountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Discount", description = "Discount management APIs")
@RestController
@RequestMapping("/api/v1/discount")
@RequiredArgsConstructor
@Validated
public class DiscountController {

    private final DiscountService discountService;

    // [GET] /api/v1/discount/sim/number/{simNumber}
    @Operation(summary = "Get SIM by SIM number")
    @GetByIdApiResponse
    @GetMapping("/sim/number/{simNumber}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'STAFF', 'ADMIN')")
    public SimDiscountResponseDto getBySimNumber(@PathVariable String simNumber) {
        return discountService.getBySimNumber(simNumber);
    }

}
