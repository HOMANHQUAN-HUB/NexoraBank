package com.nexora.bank.customer_service.service.impl;

import com.nexora.bank.customer_service.dto.investor.response.InvestmentSearchResponse;
import com.nexora.bank.customer_service.repository.investor.InvestmentRepository;
import com.nexora.bank.customer_service.service.InvestmentService;
import lombok.RequiredArgsConstructor;
import org.flywaydb.core.internal.util.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InvestmentServiceImpl implements InvestmentService {

    private final InvestmentRepository investmentRepository;

    /**
     * Search active investments for a specific product.
     * If query is blank, returns all active investments for that product.
     */
    @Transactional(readOnly = true)
    public List<InvestmentSearchResponse> searchInvestments(Long productId, String query) {
        String q = StringUtils.hasText(query) ? query.trim() : "";
        return investmentRepository.searchByProductAndQuery(productId, q)
                .stream()
                .map(inv -> new InvestmentSearchResponse(
                        inv.getId(),
                        inv.getInvestmentName(),
                        inv.getShortCode(),
                        inv.getInvestmentName() + " (" + inv.getId() + ")"
                ))
                .toList();
    }
}
