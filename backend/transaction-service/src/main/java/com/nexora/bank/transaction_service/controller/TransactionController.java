package com.nexora.bank.transaction_service.controller;

import com.nexora.bank.transaction_service.dto.common.PageResponse;
import com.nexora.bank.transaction_service.dto.purchase.response.PurchaseResponseDto;
import com.nexora.bank.transaction_service.dto.simPurchase.request.SimPurchaseRequestDto;
import com.nexora.bank.transaction_service.dto.simPurchase.response.SimPurchaseResponseDto;
import com.nexora.bank.transaction_service.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.nexora.bank.transaction_service.common.constants.product.ProductSortConstants.*;

@Tag(name = "Transaction", description = "Transaction management APIs")
@RestController
@RequestMapping("/api/v1/purchase")
@RequiredArgsConstructor
@Validated
public class TransactionController {

    private final TransactionService transactionService;

    // [GET] /api/v1/purchase/list
    @Operation(summary = "Get a list of purchases (limited to 100)")
    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    public List<PurchaseResponseDto> getAll() {
        return transactionService.getAll()
                .stream()
                .limit(100)
                .toList();
    }

    // [GET] /api/v1/purchase/{userId}?...=...&...=...
    @Operation(summary = "Get all purchases with pagination by customer ID (Only for STAFF & ADMIN)")
    @GetMapping
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    public PageResponse<PurchaseResponseDto> getUserPageById(
            @RequestParam(defaultValue = "0") @Min(MIN_PAGE) int page,
            @RequestParam(defaultValue = "10") @Min(MIN_SIZE) @Max(MAX_SIZE) int size,
            @RequestParam(defaultValue = DEFAULT_SORT_FIELD) String sort,
            @RequestParam(defaultValue = DEFAULT_SORT_DIRECTION)
            @Pattern(regexp = "^(asc|desc)$", flags = Pattern.Flag.CASE_INSENSITIVE, message = "Direction must be asc|desc|ASC|DESC") String direction,
            @PathVariable @Min(1) Long userId
    ) {
        String sortField = ALLOWED_SORT_FIELDS.contains(sort)
                ? sort
                : DEFAULT_SORT_FIELD;

        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction)
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortField));

        return transactionService.getUserPageById(pageable, userId);
    }

    // [GET] /api/v1/purchase/me?...=...&...=...
    @Operation(summary = "Get all purchases of current customer with pagination")
    @GetMapping("/me")
    @PreAuthorize("hasRole('CUSTOMER')")
    public PageResponse<PurchaseResponseDto> getMyPage(
            @RequestParam(defaultValue = "0") @Min(MIN_PAGE) int page,
            @RequestParam(defaultValue = "10") @Min(MIN_SIZE) @Max(MAX_SIZE) int size,
            @RequestParam(defaultValue = DEFAULT_SORT_FIELD) String sort,
            @RequestParam(defaultValue = DEFAULT_SORT_DIRECTION)
            @Pattern(regexp = "^(asc|desc)$", flags = Pattern.Flag.CASE_INSENSITIVE, message = "Direction must be asc|desc|ASC|DESC") String direction,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        String sortField = ALLOWED_SORT_FIELDS.contains(sort)
                ? sort
                : DEFAULT_SORT_FIELD;

        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction)
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortField));

        return transactionService.getMyPage(pageable, userId);
    }

    // [POST] /api/v1/purchase/me/sim
    @Operation(summary = "Customer buys a new product")
    @PostMapping("/me/sim")
    @ResponseStatus(HttpStatus.CREATED)
    public SimPurchaseResponseDto createSimPurchase(
            @RequestBody SimPurchaseRequestDto requestDto,
            @AuthenticationPrincipal(expression = "id") Long userId
    ) {
        return transactionService.createSimPurchase(requestDto, userId);
    }
}
