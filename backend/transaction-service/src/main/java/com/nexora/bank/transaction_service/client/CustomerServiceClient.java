package com.nexora.bank.transaction_service.client;

import com.nexora.bank.transaction_service.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(
        name = "customer-service",
        url = "${service.customer.url}",
        configuration = FeignConfig.class
)
public interface CustomerServiceClient {
}
