package com.nexora.bank.customer_service.controller.investor;

import com.nexora.bank.customer_service.dto.investor.response.ProductTreeResponse;
import com.nexora.bank.customer_service.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/customer/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /**
     * GET /api/v1/products/tree
     * Returns all active funds → groups → products as a hierarchical tree.
     * Used by the UI Product typeahead in Step 1.
     */
    @GetMapping("/tree")
    public ResponseEntity<List<ProductTreeResponse>> getProductTree() {
        return ResponseEntity.ok(productService.getActiveProductTree());
    }
}