package com.nexora.bank.product_service.controller;

import com.nexora.bank.product_service.annotations.swagger.crud.*;
import com.nexora.bank.product_service.dto.common.PageResponse;
import com.nexora.bank.product_service.dto.sim.request.CreateSimRequestDto;
import com.nexora.bank.product_service.dto.sim.request.UpdateSimRequestDto;
import com.nexora.bank.product_service.dto.sim.response.SimResponseDto;
import com.nexora.bank.product_service.service.SimService;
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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.nexora.bank.product_service.common.constants.product.ProductSortConstants.ALLOWED_SORT_FIELDS;
import static com.nexora.bank.product_service.common.constants.product.ProductSortConstants.DEFAULT_SORT_DIRECTION;
import static com.nexora.bank.product_service.common.constants.product.ProductSortConstants.DEFAULT_SORT_FIELD;
import static com.nexora.bank.product_service.common.constants.product.ProductSortConstants.MAX_SIZE;
import static com.nexora.bank.product_service.common.constants.product.ProductSortConstants.MIN_ID;
import static com.nexora.bank.product_service.common.constants.product.ProductSortConstants.MIN_PAGE;
import static com.nexora.bank.product_service.common.constants.product.ProductSortConstants.MIN_SIZE;

@Tag(name = "Sim", description = "Sim management APIs")
@RestController
@RequestMapping("/api/v1/product/sim")
@RequiredArgsConstructor
@Validated
public class SimController {

    private final SimService simService;

    // [GET] /api/v1/sim/list
    @Deprecated(since = "1.0", forRemoval = true)
    @Operation(
            summary = "Get a list of sims (limited to 100)",
            deprecated = true,
            description = "This endpoint is deprecated. Use [GET] /api/v1/sim with pagination instead."
    )
    @GetAllApiResponse
    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    public List<SimResponseDto> getAll() {
        return simService.getAll()
                .stream()
                .limit(100)
                .toList();
    }

    // [GET] /api/v1/sim?...=...&...=...
    @Operation(summary = "Get sims with pagination")
    @GetAllApiResponse
    @GetMapping
    @PreAuthorize("hasAnyRole('CUSTOMER', 'STAFF', 'ADMIN')")
    public PageResponse<SimResponseDto> getPage(
            @RequestParam(defaultValue = "0") @Min(MIN_PAGE) int page,
            @RequestParam(defaultValue = "10") @Min(MIN_SIZE) @Max(MAX_SIZE) int size,
            @RequestParam(defaultValue = DEFAULT_SORT_FIELD) String sort,
            @RequestParam(defaultValue = DEFAULT_SORT_DIRECTION)
            @Pattern(regexp = "^(asc|desc)$", flags = Pattern.Flag.CASE_INSENSITIVE, message = "Direction must be asc|desc|ASC|DESC")
            String direction) {
        String sortField = ALLOWED_SORT_FIELDS.contains(sort)
                ? sort
                : DEFAULT_SORT_FIELD;

        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction)
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortField));

        return simService.getPage(pageable);
    }

    // [GET] /api/v1/sim/{simId}
    @Operation(summary = "Get SIM by ID")
    @GetByIdApiResponse
    @GetMapping("/{simId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'STAFF', 'ADMIN')")
    public SimResponseDto getById(@PathVariable @Min(MIN_ID) Long simId) {
        return simService.getById(simId);
    }

    // [GET] /api/v1/sim/number/{simNumber}
    @Operation(summary = "Get SIM by SIM number")
    @GetByIdApiResponse
    @GetMapping("/number/{simNumber}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'STAFF', 'ADMIN')")
    public SimResponseDto getBySimNumber(@PathVariable String simNumber) {
        return simService.getBySimNumber(simNumber);
    }

    // [POST] /api/v1/sim
    @Operation(summary = "Create new sim")
    @PostApiResponse
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    public SimResponseDto create(
            @AuthenticationPrincipal(expression = "id") Long userId,
            @RequestBody @Valid CreateSimRequestDto requestDto
    ) {
        return simService.create(userId, requestDto);
    }

    // [PATCH] /api/v1/sim/{simId}
    @Operation(summary = "Update SIM by ID")
    @PutAndPatchApiResponse
    @PatchMapping("/{simId}")
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    public SimResponseDto update(
            @AuthenticationPrincipal(expression = "id") Long userId,
            @PathVariable @Min(1) Long simId,
            @RequestBody @Valid UpdateSimRequestDto requestDto) {
        return simService.update(userId, simId, requestDto);
    }

    // [PATCH] /api/v1/sim/{simId}/status
    @Operation(summary = "Update SIM status (soft-delete) by ID")
    @PutAndPatchApiResponse
    @PatchMapping("/{simId}/status")
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    public SimResponseDto softDelete(
            @AuthenticationPrincipal(expression = "id") Long userId,
            @PathVariable @Min(1) Long simId) {
        return simService.softDelete(userId, simId);
    }

    // [DELETE] /api/v1/sim/{simId}
    @Operation(summary = "Delete SIM permanently by ID")
    @DeleteApiResponse
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{simId}")
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    public void delete(
            @AuthenticationPrincipal(expression = "id") Long userId,
            @PathVariable @Min(1) Long simId
    ) {
        simService.delete(userId, simId);
    }
}

