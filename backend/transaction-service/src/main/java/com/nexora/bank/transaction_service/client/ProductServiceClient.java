package com.nexora.bank.transaction_service.client;

import com.nexora.bank.transaction_service.client.dto.sim.response.SimDiscountResponseDto;
import com.nexora.bank.transaction_service.client.dto.sim.response.SimResponseDto;
import com.nexora.bank.transaction_service.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "product-service",
        url = "${service.product.url}",
        configuration = FeignConfig.class
)
public interface ProductServiceClient {

    @GetMapping("/api/v1/sim/number/{simNumber}")
    SimResponseDto getBySimNumber(@PathVariable String simNumber);

    @GetMapping("/api/v1/discount/sim/number/{simNumber}")
    SimDiscountResponseDto getSimDiscountDetail(@PathVariable String simNumber);
}
