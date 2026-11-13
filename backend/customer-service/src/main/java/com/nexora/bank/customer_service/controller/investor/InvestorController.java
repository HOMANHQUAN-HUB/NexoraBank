package com.nexora.bank.customer_service.controller.investor;

import com.nexora.bank.customer_service.dto.common.PageResponse;
import com.nexora.bank.customer_service.dto.investor.request.CreateInvestorRequest;
import com.nexora.bank.customer_service.dto.investor.request.InvestorSearchRequestDto;
import com.nexora.bank.customer_service.dto.investor.request.UpdateInvestorRequest;
import com.nexora.bank.customer_service.dto.investor.response.AccountRowResponse;
import com.nexora.bank.customer_service.dto.investor.response.CreateInvestorResponse;
import com.nexora.bank.customer_service.dto.investor.response.InvestorDetailResponse;
import com.nexora.bank.customer_service.dto.investor.response.InvestorResponseDto;
import com.nexora.bank.customer_service.dto.investor.response.OnboardInvestorsResponse;
import com.nexora.bank.customer_service.enums.common.Status;
import com.nexora.bank.customer_service.search.InvestorSearchResponse;
import com.nexora.bank.customer_service.search.InvestorSearchService;
import com.nexora.bank.customer_service.service.InvestorMaintenanceService;
import com.nexora.bank.customer_service.service.InvestorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import static com.nexora.bank.customer_service.common.constants.investor.InvestorSortConstants.ALLOWED_SORT_FIELDS;
import static com.nexora.bank.customer_service.common.constants.investor.InvestorSortConstants.DEFAULT_SORT_DIRECTION;
import static com.nexora.bank.customer_service.common.constants.investor.InvestorSortConstants.DEFAULT_SORT_FIELD;
import static com.nexora.bank.customer_service.common.constants.investor.InvestorSortConstants.MAX_SIZE;
import static com.nexora.bank.customer_service.common.constants.investor.InvestorSortConstants.MIN_PAGE;
import static com.nexora.bank.customer_service.common.constants.investor.InvestorSortConstants.MIN_SIZE;

@Tag(name = "Investor", description = "Investor management APIs")
@RestController
@RequestMapping("/api/v1/customer/investor")
@RequiredArgsConstructor
@Validated
@Slf4j
public class InvestorController {

    private final InvestorService investorService;
    private final InvestorMaintenanceService investorMaintenanceService;
    private final InvestorSearchService investorSearchService;

    @GetMapping("/test-log")
    public String testLog() {
        log.info("Customer Service connected to Logstash");
        log.warn("Testing warning log");
        return "OK";
    }

    // [GET] /api/v1/customer/investor?...=...&...=...
    @Operation(summary = "Get investors with pagination")
    @GetMapping
    @PreAuthorize("hasAnyRole('CUSTOMER', 'STAFF', 'ADMIN')")
    public PageResponse<InvestorResponseDto> getPage(
            @RequestParam(defaultValue = "0") @Min(MIN_PAGE) int page,
            @RequestParam(defaultValue = "10") @Min(MIN_SIZE) @Max(MAX_SIZE) int size,
            @RequestParam(defaultValue = DEFAULT_SORT_FIELD) String sort,
            @RequestParam(defaultValue = DEFAULT_SORT_DIRECTION)
            @Pattern(regexp = "^(asc|desc)$", flags = Pattern.Flag.CASE_INSENSITIVE, message = "Direction must be asc|desc|ASC|DESC")
            String direction,
            @RequestParam(required = false) Long investorId,
            @RequestParam(required = false) String investorName,
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) Long accountId,
            @RequestParam(required = false) LocalDate dobFrom,
            @RequestParam(required = false) LocalDate dobTo,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String postCode,
            @RequestParam(required = false, defaultValue = "false") boolean activeOnly
    ) {
        String sortField = ALLOWED_SORT_FIELDS.contains(sort) ? sort : DEFAULT_SORT_FIELD;
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction)
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortField));

        return investorService.getPage(
                new InvestorSearchRequestDto(
                        investorId, investorName, status, accountId,
                        dobFrom, dobTo, email, postCode, activeOnly
                ),
                pageable
        );
    }

    /**
     * POST /api/v1/investors
     * Creates a new Investor + InvestorAccount + optional InvestorAccountInvestments.
     * On success → 201 Created with investorId and accountId.
     */
    @PostMapping
    public ResponseEntity<CreateInvestorResponse> createInvestor(
            @Valid @RequestBody CreateInvestorRequest request
    ) {
        CreateInvestorResponse response = investorService.createInvestor(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * POST /api/v1/customer/investor/onboard
     * Upload CSV -> launch Spring Batch job (investorOnboardingJob) để onboard hàng loạt.
     * Job chạy đồng bộ (jobLauncher.run block), nên response chỉ trả về sau khi job chạy xong.
     */
    @Operation(summary = "Bulk onboard investors from a CSV file via Spring Batch")
    @PostMapping(value = "/onboard", consumes = "multipart/form-data")
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    public ResponseEntity<OnboardInvestorsResponse> onboardInvestorsFromCsv(
            @RequestParam("file") MultipartFile file
    ) throws IOException {
        return ResponseEntity.accepted().body(investorService.onboardInvestorsFromCsv(file));
    }

    @Operation(summary = "Get investor detail by ID")
    @GetMapping("/{investorId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'STAFF', 'ADMIN')")
    public ResponseEntity<InvestorDetailResponse> getDetail(
            @PathVariable Long investorId
    ) {
        return ResponseEntity.ok(investorMaintenanceService.getInvestorDetail(investorId));
    }

    /**
     * GET /api/v1/customer/investor/{investorId}/accounts
     * Returns account list for the Dashboard tab.
     */
    @Operation(summary = "Get investor account list")
    @GetMapping("/{investorId}/accounts")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'STAFF', 'ADMIN')")
    public ResponseEntity<List<AccountRowResponse>> getAccounts(
            @PathVariable Long investorId
    ) {
        return ResponseEntity.ok(investorMaintenanceService.getInvestorAccounts(investorId));
    }

    /**
     * PATCH /api/v1/customer/investor/{investorId}
     * Updates investor personal/contact/address info.
     * Returns updated InvestorDetailResponse.
     */
    @Operation(summary = "Update investor detail")
    @PatchMapping("/{investorId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'STAFF', 'ADMIN')")
    public ResponseEntity<InvestorDetailResponse> updateInvestor(
            @PathVariable Long investorId,
            @Valid @RequestBody UpdateInvestorRequest request
    ) {
        return ResponseEntity.ok(investorMaintenanceService.updateInvestor(investorId, request));
    }

    @GetMapping("/search-es")
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    public Page<InvestorSearchResponse> searchElasticsearch(
            @RequestParam(required = false) String investorName,
            @RequestParam(required = false) Long investorId,
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) Long accountId,
            @RequestParam(required = false) LocalDate dobFrom,
            @RequestParam(required = false) LocalDate dobTo,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String postCode,
            @RequestParam(defaultValue = "false") boolean activeOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        InvestorSearchRequestDto filter = new InvestorSearchRequestDto(
                investorId, investorName, status, accountId,
                dobFrom, dobTo, email, postCode, activeOnly
        );

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("investorId").ascending()
        );

        return investorSearchService.search(filter, pageable)
                .map(InvestorSearchResponse::from);
    }
}