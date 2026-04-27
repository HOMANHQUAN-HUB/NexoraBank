package com.nexora.bank.customer_service.service;

import com.nexora.bank.customer_service.dto.investor.response.InvestmentSearchResponse;

import java.util.List;

public interface InvestmentService {
    List<InvestmentSearchResponse> searchInvestments(Long productId, String query);
}
