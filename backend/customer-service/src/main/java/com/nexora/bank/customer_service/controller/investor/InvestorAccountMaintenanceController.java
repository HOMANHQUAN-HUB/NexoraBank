package com.nexora.bank.customer_service.controller.investor;

import com.nexora.bank.customer_service.dto.investorAccount.request.UpdateAccountDetailRequest;
import com.nexora.bank.customer_service.dto.investorAccount.request.UpdateInvestmentStrategiesRequest;
import com.nexora.bank.customer_service.dto.investorAccount.response.InvestmentRowResponse;
import com.nexora.bank.customer_service.dto.investorAccount.response.InvestorAccountDetailResponse;
import com.nexora.bank.customer_service.dto.investorAccount.response.InvestorAccountHeaderResponse;
import com.nexora.bank.customer_service.service.InvestorAccountMaintenanceService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// InvestorAccountMaintenanceController.java
@Tag(name = "Investor Account Maintenance")
@RestController
@RequestMapping("/api/v1/customer/investor-account")
@RequiredArgsConstructor
@Validated
public class InvestorAccountMaintenanceController {

    private final InvestorAccountMaintenanceService service;

    @GetMapping("/{investorAccountId}/header")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'STAFF', 'ADMIN')")
    public ResponseEntity<InvestorAccountHeaderResponse> getHeader(
            @PathVariable Long investorAccountId) {
        return ResponseEntity.ok(service.getHeader(investorAccountId));
    }

    @GetMapping("/{investorAccountId}/investments")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'STAFF', 'ADMIN')")
    public ResponseEntity<List<InvestmentRowResponse>> getInvestments(
            @PathVariable Long investorAccountId) {
        return ResponseEntity.ok(service.getInvestments(investorAccountId));
    }

    @GetMapping("/{investorAccountId}/details")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'STAFF', 'ADMIN')")
    public ResponseEntity<InvestorAccountDetailResponse> getAccountDetail(
            @PathVariable Long investorAccountId) {
        return ResponseEntity.ok(service.getAccountDetail(investorAccountId));
    }

    @PatchMapping("/{investorAccountId}/details")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'STAFF', 'ADMIN')")
    public ResponseEntity<InvestorAccountDetailResponse> updateAccountDetail(
            @PathVariable Long investorAccountId,
            @Valid @RequestBody UpdateAccountDetailRequest request) {
        return ResponseEntity.ok(service.updateAccountDetail(investorAccountId, request));
    }

    @PatchMapping("/{investorAccountId}/investments")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'STAFF', 'ADMIN')")
    public ResponseEntity<List<InvestmentRowResponse>> updateInvestments(
            @PathVariable Long investorAccountId,
            @Valid @RequestBody UpdateInvestmentStrategiesRequest request) {
        return ResponseEntity.ok(service.updateInvestmentStrategies(investorAccountId, request));
    }

    @DeleteMapping("/{investorAccountId}/investments/{investmentId}")
    public ResponseEntity<List<InvestmentRowResponse>> deleteInvestment(
            @PathVariable Long investorAccountId,
            @PathVariable Long investmentId) {
        return ResponseEntity.ok(
                service.deleteInvestment(investorAccountId, investmentId)
        );
    }
}