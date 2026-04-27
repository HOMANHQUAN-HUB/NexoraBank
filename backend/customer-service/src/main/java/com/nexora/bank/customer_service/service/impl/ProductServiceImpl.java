package com.nexora.bank.customer_service.service.impl;

import com.nexora.bank.customer_service.dto.investor.response.ProductTreeResponse;
import com.nexora.bank.customer_service.dto.investor.response.ProductTreeResponse.ProductGroupNode;
import com.nexora.bank.customer_service.dto.investor.response.ProductTreeResponse.ProductNode;
import com.nexora.bank.customer_service.entity.investor.Fund;
import com.nexora.bank.customer_service.entity.investor.Product;
import com.nexora.bank.customer_service.entity.investor.ProductGroup;
import com.nexora.bank.customer_service.enums.common.Status;
import com.nexora.bank.customer_service.repository.investor.FundRepository;
import com.nexora.bank.customer_service.repository.investor.ProductGroupRepository;
import com.nexora.bank.customer_service.repository.investor.ProductRepository;
import com.nexora.bank.customer_service.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final FundRepository fundRepository;
    private final ProductGroupRepository productGroupRepository;
    private final ProductRepository productRepository;

    /**
     * Build a hierarchical Fund → Group → Product tree.
     * Only ACTIVE entities at every level are included.
     */
    @Transactional(readOnly = true)
    public List<ProductTreeResponse> getActiveProductTree() {
        // 1. Active funds
        List<Fund> activeFunds = fundRepository.findAllByFundStatus(Status.ACTIVE);
        if (activeFunds.isEmpty()) return List.of();

        List<Long> fundIds = activeFunds.stream().map(Fund::getId).toList();

        // 2. Active groups belonging to active funds
        List<ProductGroup> activeGroups =
                productGroupRepository.findAllByFundIdInAndProductStatus(fundIds, Status.ACTIVE);

        List<Long> groupIds = activeGroups.stream().map(ProductGroup::getId).toList();

        // 3. Active products belonging to active groups
        List<Product> activeProducts =
                productRepository.findAllByProductGroupIdInAndProductStatus(groupIds, Status.ACTIVE);

        // 4. Build maps for O(1) lookup
        Map<Long, List<Product>> productsByGroup = activeProducts.stream()
                .collect(Collectors.groupingBy(Product::getProductGroupId));

        Map<Long, List<ProductGroup>> groupsByFund = activeGroups.stream()
                .collect(Collectors.groupingBy(ProductGroup::getFundId));

        // 5. Assemble tree
        return activeFunds.stream()
                .map(fund -> {
                    List<ProductGroupNode> groupNodes = groupsByFund
                            .getOrDefault(fund.getId(), List.of())
                            .stream()
                            .map(group -> {
                                List<ProductNode> productNodes = productsByGroup
                                        .getOrDefault(group.getId(), List.of())
                                        .stream()
                                        .map(product -> new ProductNode(
                                                product.getId(),
                                                product.getProductName(),
                                                product.getShortCode(),
                                                product.getProductType().name(),
                                                // display: "FundCode / GroupCode / ProductName"
                                                fund.getShortCode() + " / " + group.getShortCode() + " / " + product.getProductName()
                                        ))
                                        .toList();
                                return new ProductGroupNode(
                                        group.getId(),
                                        group.getProductGroupName(),
                                        group.getShortCode(),
                                        productNodes
                                );
                            })
                            .toList();
                    return new ProductTreeResponse(
                            fund.getId(),
                            fund.getFundName(),
                            fund.getShortCode(),
                            groupNodes
                    );
                })
                .toList();
    }
}