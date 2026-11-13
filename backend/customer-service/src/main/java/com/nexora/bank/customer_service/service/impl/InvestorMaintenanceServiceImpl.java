package com.nexora.bank.customer_service.service.impl;

import com.nexora.bank.customer_service.dto.investor.request.UpdateInvestorRequest;
import com.nexora.bank.customer_service.dto.investor.response.AccountRowResponse;
import com.nexora.bank.customer_service.dto.investor.response.InvestorDetailResponse;
import com.nexora.bank.customer_service.entity.investor.Investor;
import com.nexora.bank.customer_service.entity.investor.InvestorAccount;
import com.nexora.bank.customer_service.entity.investor.InvestorAddress;
import com.nexora.bank.customer_service.enums.common.Gender;
import com.nexora.bank.customer_service.enums.investor.ContactMethod;
import com.nexora.bank.customer_service.enums.investor.Title;
import com.nexora.bank.customer_service.event.InvestorChangedEvent;
import com.nexora.bank.customer_service.exception.ResourceNotFoundException;
import com.nexora.bank.customer_service.repository.investor.InvestorAccountRepository;
import com.nexora.bank.customer_service.repository.investor.InvestorAddressRepository;
import com.nexora.bank.customer_service.repository.investor.InvestorRepository;
import com.nexora.bank.customer_service.service.InvestorMaintenanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvestorMaintenanceServiceImpl implements InvestorMaintenanceService {

    private static final String HARDCODED_ADVISER  = "Mr. Cool Adviser";
    private static final String HARDCODED_CURRENCY = "AUD";
    private static final String FUND_PREFIX        = "Fund name / Product group name / ";

    private final InvestorRepository investorRepository;
    private final InvestorAddressRepository investorAddressRepository;
    private final InvestorAccountRepository investorAccountRepository;
    private final ApplicationEventPublisher eventPublisher;

    /* ─── GET detail ───────────────────────────────────────────── */
    @Override
    @Transactional(readOnly = true)
    public InvestorDetailResponse getInvestorDetail(Long investorId) {
        Investor investor = findInvestor(investorId);
        InvestorAddress addr = investorAddressRepository
                .findByInvestorId(investorId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Address not found for investor id=" + investorId));

        return toDetailResponse(investor, addr);
    }

    /* ─── GET accounts ─────────────────────────────────────────── */
    @Override
    @Transactional(readOnly = true)
    public List<AccountRowResponse> getInvestorAccounts(Long investorId) {
        findInvestor(investorId); // validate exists
        List<InvestorAccount> accounts = investorAccountRepository.findAllByInvestorIdOrderByIdDesc(investorId);

        return accounts.stream().map(this::toAccountRow).toList();
    }

    /* ─── PATCH investor ───────────────────────────────────────── */
    @Override
    @Transactional
    public InvestorDetailResponse updateInvestor(Long investorId, UpdateInvestorRequest req) {
        Investor investor = findInvestor(investorId);
        InvestorAddress addr = investorAddressRepository
                .findByInvestorId(investorId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Address not found for investor id=" + investorId));

        // Update investor fields
        if (req.title() != null && !req.title().isBlank()) {
            investor.setTitle(Title.valueOf(req.title().toUpperCase()));
        }
        investor.setGivenName(req.givenName());
        investor.setSurname(req.surname());
        investor.setGender(Gender.valueOf(req.gender().toUpperCase()));
        investor.setDateOfBirth(req.dateOfBirth());
        investor.setRetirementAge(req.retirementAge());
        investor.setTaxFileNumber(req.taxFileNumber());
        investor.setEmail(nullToEmpty(req.email()));
        investor.setPrimaryPhone(nullToEmpty(req.primaryPhone()));
        investor.setMobile(nullToEmpty(req.mobile()));
        investor.setSecondaryPhone(nullToEmpty(req.secondaryPhone()));
        investor.setPreferredContactMethod(
                ContactMethod.valueOf(req.preferredContactMethod().toUpperCase()));
        investor.setNextBestContactMethod(
                ContactMethod.valueOf(req.nextBestContactMethod().toUpperCase()));

        // Update address fields
        addr.setStreetNumber(req.streetNumber());
        addr.setPropertyName(req.propertyName());
        addr.setStreetName1(req.streetName1());
        addr.setStreetName2(req.streetName2());
        addr.setCity(req.city());
        addr.setDistrict(req.district());
        addr.setPostCode(req.postCode());
        //if (req.country() != null) addr.setCountry(req.country());

        investorRepository.save(investor);
        investorAddressRepository.save(addr);
        log.info("Updated investor id={}", investorId);

        eventPublisher.publishEvent(
                new InvestorChangedEvent(investorId)
        );

        return toDetailResponse(investor, addr);
    }

    /* ─── Private helpers ──────────────────────────────────────── */

    private Investor findInvestor(Long investorId) {
        return investorRepository.findById(investorId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Investor not found: id=" + investorId));
    }

    private InvestorDetailResponse toDetailResponse(Investor investor, InvestorAddress addr) {
        return new InvestorDetailResponse(
                investor.getId(),
                investor.getTitle() != null ? investor.getTitle().name() : null,
                investor.getGivenName(),
                investor.getSurname(),
                investor.getGender() != null ? investor.getGender().name() : null,
                investor.getDateOfBirth(),
                investor.getRetirementAge(),
                investor.getTaxFileNumber(),
                investor.getEmail(),
                investor.getPrimaryPhone(),
                investor.getMobile(),
                investor.getSecondaryPhone(),
                investor.getPreferredContactMethod() != null
                        ? investor.getPreferredContactMethod().name() : null,
                investor.getNextBestContactMethod() != null
                        ? investor.getNextBestContactMethod().name() : null,
                //addr.getCountry() != null ? addr.getCountry() : "Australia",
                addr.getStreetNumber(),
                addr.getPropertyName(),
                addr.getStreetName1(),
                addr.getStreetName2(),
                addr.getCity(),
                addr.getDistrict(),
                addr.getPostCode(),
                investor.getStatus() != null ? investor.getStatus().name() : "ACTIVE",
                BigDecimal.ZERO,        // totalBalance — hardcoded for now
                HARDCODED_CURRENCY
        );
    }

    private AccountRowResponse toAccountRow(InvestorAccount acc) {
        String productName;
        String productType;
        String fullLabel;

        if (acc.getProduct() != null) {
            productName = acc.getProduct().getProductName();
            // "ACCUMULATION" → "Accumulation", "PENSION" → "Pension"
            productType = capitalize(acc.getProduct().getProductType().name());
            fullLabel   = FUND_PREFIX + productName;
        } else {
            productName = "Unknown";
            productType = "Unknown";
            fullLabel   = FUND_PREFIX + productName;
        }

        return new AccountRowResponse(
                acc.getId(),
                productName,
                fullLabel,
                productType,
                acc.getStatus() != null ? acc.getStatus().name() : "ACTIVE",
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                HARDCODED_ADVISER
        );
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return s.charAt(0) + s.substring(1).toLowerCase();
    }

    private String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}
