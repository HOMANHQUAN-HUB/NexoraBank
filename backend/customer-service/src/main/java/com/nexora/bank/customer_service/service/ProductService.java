package com.nexora.bank.customer_service.service;

import com.nexora.bank.customer_service.dto.investor.response.ProductTreeResponse;

import java.util.List;

public interface ProductService {
    List<ProductTreeResponse> getActiveProductTree();
}
