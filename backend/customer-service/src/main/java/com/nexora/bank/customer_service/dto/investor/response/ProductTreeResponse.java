package com.nexora.bank.customer_service.dto.investor.response;

import java.util.List;

public record ProductTreeResponse(
        Long fundId,
        String fundName,
        String fundShortCode,
        List<ProductGroupNode> groups
) {
    public record ProductGroupNode(
            Long groupId,
            String groupName,
            String groupShortCode,
            List<ProductNode> products
    ) {}

    public record ProductNode(
            Long productId,
            String productName,
            String productShortCode,
            String productType,
            String displayLabel   // "FundShortCode / GroupShortCode / ProductName"
    ) {}
}