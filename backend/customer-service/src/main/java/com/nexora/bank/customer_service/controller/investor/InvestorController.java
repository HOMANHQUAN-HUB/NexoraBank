package com.nexora.bank.customer_service.controller.investor;

import com.nexora.bank.customer_service.dto.common.PageResponse;
import com.nexora.bank.customer_service.dto.investor.request.CreateInvestorRequest;
import com.nexora.bank.customer_service.dto.investor.request.InvestorSearchRequestDto;
import com.nexora.bank.customer_service.dto.investor.response.CreateInvestorResponse;
import com.nexora.bank.customer_service.dto.investor.response.InvestorResponseDto;
import com.nexora.bank.customer_service.enums.common.Status;
import com.nexora.bank.customer_service.service.InvestorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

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
public class InvestorController {

    private final InvestorService investorService;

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
}
