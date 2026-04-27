package com.nexora.bank.customer_service.controller.investor;

import com.nexora.bank.customer_service.dto.investor.response.InvestmentSearchResponse;
import com.nexora.bank.customer_service.service.InvestmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/customer/investments")
@RequiredArgsConstructor
public class InvestmentController {

    private final InvestmentService investmentService;

    /**
     * GET /api/v1/investments/search?productId=1&query=equities
     * Returns active investments matching the search query for a given product.
     * Used by the UI Investment typeahead in Step 2.
     *
     * @param productId  ID of the product selected in Step 1 (required)
     * @param query      partial name or ID to search (optional, blank = all)
     */
    @GetMapping("/search")
    public ResponseEntity<List<InvestmentSearchResponse>> searchInvestments(
            @RequestParam Long productId,
            @RequestParam(required = false, defaultValue = "") String query
    ) {
        return ResponseEntity.ok(investmentService.searchInvestments(productId, query));
    }
}