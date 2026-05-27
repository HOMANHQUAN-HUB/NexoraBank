package com.nexora.bank.customer_service.service.impl;

import com.nexora.bank.customer_service.dto.common.PageResponse;
import com.nexora.bank.customer_service.dto.investor.request.CreateInvestorRequest;
import com.nexora.bank.customer_service.dto.investor.request.InvestmentAllocationRequest;
import com.nexora.bank.customer_service.dto.investor.request.InvestorSearchRequestDto;
import com.nexora.bank.customer_service.dto.investor.response.CreateInvestorResponse;
import com.nexora.bank.customer_service.dto.investor.response.InvestorResponseDto;
import com.nexora.bank.customer_service.entity.investor.*;
import com.nexora.bank.customer_service.enums.common.Gender;
import com.nexora.bank.customer_service.enums.common.Status;
import com.nexora.bank.customer_service.enums.investor.ContactMethod;
import com.nexora.bank.customer_service.enums.investor.Title;
import com.nexora.bank.customer_service.exception.ResourceNotFoundException;
import com.nexora.bank.customer_service.mapper.investor.InvestorMapper;
import com.nexora.bank.customer_service.repository.investor.*;
import com.nexora.bank.customer_service.service.InvestorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvestorServiceImpl implements InvestorService {

    private static final BigDecimal HUNDRED = new BigDecimal("100.000000");
    private static final int STRATEGY_SCALE = 6;

    private final InvestorMapper investorMapper;
    private final InvestorRepository investorRepository;
    private final InvestorAddressRepository investorAddressRepository;
    private final InvestorAccountRepository investorAccountRepository;
    private final InvestorAccountInvestmentRepository investorAccountInvestmentRepository;
    private final ProductRepository productRepository;
    private final InvestmentRepository investmentRepository;
    private final UnitPriceRepository unitPriceRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<InvestorResponseDto> getPage(
            InvestorSearchRequestDto filter, Pageable pageable) {
        return PageResponse.from(
                investorRepository.findInvestorPage(
                        filter.investorId(),
                        filter.investorName(),
                        filter.status(),
                        filter.accountId(),
                        filter.dobFrom(),
                        filter.dobTo(),
                        filter.email(),
                        filter.postCode(),
                        filter.activeOnly(),
                        pageable
                ).map(investorMapper::projectionToDto)
        );
    }

    @Transactional
    public CreateInvestorResponse createInvestor(CreateInvestorRequest req) {

        // ── 1. Validate product ─────────────────────────────
        Product product = productRepository.findById(req.productId())
                .filter(p -> p.getProductStatus() == Status.ACTIVE)
                .orElseThrow(() -> new RuntimeException("Product not found or inactive: " + req.productId()));

        // ── 2. Validate TFN (8-9 digits — also caught by @Pattern but double-check) ──
        if (!req.taxFileNumber().matches("^\\d{8,9}$")) {
            throw new RuntimeException("Tax File Number must be 8 or 9 numeric digits.");
        }

        // ── 3. Validate postcode (4-25 chars) ──────────────
        if (req.postCode().length() < 4 || req.postCode().length() > 25) {
            throw new RuntimeException("Post code must be between 4 and 25 characters.");
        }

        // ── 4. Validate investments if provided ─────────────
        List<InvestmentAllocationRequest> investments =
                CollectionUtils.isEmpty(req.investments()) ? List.of() : req.investments();

        if (!investments.isEmpty()) {
            validateInvestments(investments, req.productId());
        }

        // ── 5. Persist Investor ─────────────────────────────
        Investor investor = buildInvestor(req);
        investor = investorRepository.save(investor);
        log.info("Saved investor id={}", investor.getId());

        // ── 6. Persist InvestorAddress ──────────────────────
        InvestorAddress address = buildAddress(req, investor);
        investorAddressRepository.save(address);

        // ── 7. Persist InvestorAccount ──────────────────────
        InvestorAccount account = new InvestorAccount();
        account.setStatus(Status.ACTIVE);
        account.setInvestor(investor);
        account.setProduct(product);
        account.setStartDate(req.startDate());
        account = investorAccountRepository.save(account);
        log.info("Saved investor_account id={}", account.getId());

        // ── 8. Persist InvestorAccountInvestments ───────────
        if (!investments.isEmpty()) {
            persistAllocations(investments, account.getId());
        }

        return new CreateInvestorResponse(
                investor.getId(),
                account.getId(),
                "Investor created successfully."
        );
    }

    // ── Private helpers ──────────────────────────────────────

    private void validateInvestments(List<InvestmentAllocationRequest> investments, Long productId) {
        // Check all IDs belong to the product and are ACTIVE
        List<Long> ids = investments.stream().map(InvestmentAllocationRequest::investmentId).toList();
        long validCount = investmentRepository.countValidInvestments(ids, productId);
        if (validCount != ids.size()) {
            throw new RuntimeException(
                    "One or more investments are invalid, inactive, or do not belong to the selected product.");
        }

        // Check strategy total == 100.000000%
        BigDecimal total = investments.stream()
                .map(InvestmentAllocationRequest::strategyPct)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(STRATEGY_SCALE, RoundingMode.HALF_UP);

        if (total.compareTo(HUNDRED) != 0) {
            throw new RuntimeException(
                    "The total of all investment strategies must equal 100.000000%. Current total: " + total + "%");
        }
    }

    private void persistAllocations(List<InvestmentAllocationRequest> investments, Long accountId) {
        List<InvestorAccountInvestment> allocations = new ArrayList<>();
        for (InvestmentAllocationRequest alloc : investments) {
            UnitPrice latestPrice = unitPriceRepository
                    .findLatestByInvestmentId(alloc.investmentId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "No unit price found for investment id=" + alloc.investmentId()));

            InvestorAccountInvestment iai = new InvestorAccountInvestment();
            iai.setInvestmentId(alloc.investmentId());
            iai.setInvestorAccountId(accountId);
            iai.setStrategy(alloc.strategyPct().setScale(STRATEGY_SCALE, RoundingMode.HALF_UP));
            iai.setUnitPriceId(latestPrice.getId());
            // balance and units start at zero on creation
            iai.setBalance(BigDecimal.ZERO);
            iai.setUnits(BigDecimal.ZERO);
            allocations.add(iai);
        }
        investorAccountInvestmentRepository.saveAll(allocations);
        log.info("Saved {} investment allocations for account_id={}", allocations.size(), accountId);
    }

    private Investor buildInvestor(CreateInvestorRequest req) {
        Investor investor = new Investor();
        investor.setGivenName(req.givenName());
        investor.setSurname(req.surname());
        investor.setDateOfBirth(req.dateOfBirth());
        investor.setStatus(Status.ACTIVE);
        investor.setTitle(req.title() != null ? Title.valueOf(req.title().toUpperCase()) : Title.MR);
        investor.setGender(Gender.valueOf(req.gender().toUpperCase()));
        investor.setRetirementAge(req.retirementAge());
        investor.setTaxFileNumber(req.taxFileNumber());
        investor.setEmail(req.email() != null ? req.email() : "");
        investor.setPrimaryPhone(req.primaryPhone() != null ? req.primaryPhone() : "");
        investor.setPreferredContactMethod(ContactMethod.valueOf(req.preferredContactMethod().toUpperCase()));
        investor.setNextBestContactMethod(ContactMethod.valueOf(req.nextBestContactMethod().toUpperCase()));
        investor.setMobile(req.mobile() != null ? req.mobile() : "");
        investor.setSecondaryPhone(req.secondaryPhone() != null ? req.secondaryPhone() : "");
        return investor;
    }

    private InvestorAddress buildAddress(CreateInvestorRequest req, Investor investor) {
        InvestorAddress addr = new InvestorAddress();
        addr.setStreetNumber(req.streetNumber());
        addr.setStreetName1(req.streetName1());
        addr.setStreetName2(req.streetName2());
        addr.setCity(req.townCity());
        addr.setPropertyName(req.propertyName());
        addr.setDistrict(req.district());
        addr.setPostCode(req.postCode());
        addr.setInvestor(investor);
        return addr;
    }
}
