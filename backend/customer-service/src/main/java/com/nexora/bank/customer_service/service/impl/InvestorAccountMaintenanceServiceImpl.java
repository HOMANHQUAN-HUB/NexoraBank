package com.nexora.bank.customer_service.service.impl;

import com.nexora.bank.customer_service.dto.investorAccount.request.UpdateAccountDetailRequest;
import com.nexora.bank.customer_service.dto.investorAccount.request.UpdateInvestmentStrategiesRequest;
import com.nexora.bank.customer_service.dto.investorAccount.request.UpdateInvestmentStrategyItem;
import com.nexora.bank.customer_service.dto.investorAccount.response.InvestmentRowResponse;
import com.nexora.bank.customer_service.dto.investorAccount.response.InvestorAccountDetailResponse;
import com.nexora.bank.customer_service.dto.investorAccount.response.InvestorAccountHeaderResponse;
import com.nexora.bank.customer_service.entity.investor.*;
import com.nexora.bank.customer_service.exception.BadRequestException;
import com.nexora.bank.customer_service.exception.ResourceNotFoundException;
import com.nexora.bank.customer_service.repository.investor.*;
import com.nexora.bank.customer_service.service.InvestorAccountMaintenanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvestorAccountMaintenanceServiceImpl implements InvestorAccountMaintenanceService {

    private static final String HARDCODED_CURRENCY = "AUD";
    private static final BigDecimal TOTAL_STRATEGY  = new BigDecimal("100.000000");

    private final InvestorAccountRepository investorAccountRepository;
    private final InvestorAccountInvestmentRepository investorAccountInvestmentRepository;
    private final InvestmentRepository             investmentRepository;
    private final UnitPriceRepository              unitPriceRepository;
    private final ProductRepository productRepository;
    private final ProductGroupRepository productGroupRepository;
    private final FundRepository fundRepository;

    /* ── GET header ──────────────────────────────────────────────── */
    @Override
    @Transactional(readOnly = true)
    public InvestorAccountHeaderResponse getHeader(Long investorAccountId) {
        InvestorAccount account = findAccount(investorAccountId);
        Investor investor = account.getInvestor();

        String productName = resolveProductName(account.getProductId());
        BigDecimal totalBalance = calcTotalBalance(investorAccountId);

        return new InvestorAccountHeaderResponse(
                account.getId(),
                investor.getId(),
                investor.getTitle() != null ? investor.getTitle().name() : null,
                investor.getGivenName(),
                investor.getSurname(),
                productName,
                totalBalance,
                HARDCODED_CURRENCY,
                account.getStatus() != null ? account.getStatus().name() : "ACTIVE"
        );
    }

    /* ── GET investments (Dashboard + Investments tab) ───────────── */
    @Override
    @Transactional(readOnly = true)
    public List<InvestmentRowResponse> getInvestments(Long investorAccountId) {
        findAccount(investorAccountId); // validate exists

        List<InvestorAccountInvestment> rows =
                investorAccountInvestmentRepository
                        .findAllByInvestorAccountIdOrderByIdDesc(investorAccountId);

        return rows.stream().map(this::toInvestmentRow).toList();
    }

    /* ── GET account detail ──────────────────────────────────────── */
    @Override
    @Transactional(readOnly = true)
    public InvestorAccountDetailResponse getAccountDetail(Long investorAccountId) {
        InvestorAccount account = findAccount(investorAccountId);
        return buildAccountDetailResponse(account);
    }

    /* ── PATCH account detail (start date) ───────────────────────── */
    @Override
    @Transactional
    public InvestorAccountDetailResponse updateAccountDetail(
            Long investorAccountId, UpdateAccountDetailRequest req) {

        validateStartDate(req.startDate());

        InvestorAccount account = findAccount(investorAccountId);
        account.setStartDate(req.startDate());
        investorAccountRepository.save(account);
        log.info("Updated startDate for investorAccountId={}", investorAccountId);

        return buildAccountDetailResponse(account);
    }

    /* ── PATCH investment strategies ─────────────────────────────── */
    @Override
    @Transactional
    public List<InvestmentRowResponse> updateInvestmentStrategies(
            Long investorAccountId, UpdateInvestmentStrategiesRequest req) {

        findAccount(investorAccountId); // validate exists

        // Validate total strategy == 100
        BigDecimal total = req.investments().stream()
                .map(UpdateInvestmentStrategyItem::strategy)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (total.compareTo(TOTAL_STRATEGY) != 0) {
            throw new BadRequestException(
                    "The total of all investment strategies must equal 100%.");
        }

        // Fetch all rows for this account, build a lookup map
        List<InvestorAccountInvestment> existing =
                investorAccountInvestmentRepository
                        .findAllByInvestorAccountIdOrderByIdDesc(investorAccountId);

        Map<Long, InvestorAccountInvestment> byId = existing.stream()
                .collect(Collectors.toMap(InvestorAccountInvestment::getId, Function.identity()));

        for (UpdateInvestmentStrategyItem item : req.investments()) {
            InvestorAccountInvestment row = byId.get(item.id());
            if (row == null) {
                throw new ResourceNotFoundException(
                        "InvestorAccountInvestment not found: id=" + item.id());
            }
            row.setStrategy(item.strategy());
        }

        investorAccountInvestmentRepository.saveAll(existing);
        log.info("Updated strategies for investorAccountId={}", investorAccountId);

        return existing.stream().map(this::toInvestmentRow).toList();
    }

    /* ── DELETE investment ───────────────────────────────────────────── */
    @Override
    @Transactional
    public List<InvestmentRowResponse> deleteInvestment(Long investorAccountId, Long investmentId) {
        findAccount(investorAccountId); // validate account exists

        InvestorAccountInvestment target = investorAccountInvestmentRepository
                .findById(investmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "InvestorAccountInvestment not found: id=" + investmentId));

        // Đảm bảo investment thuộc đúng account này
        if (!target.getInvestorAccountId().equals(investorAccountId)) {
            throw new BadRequestException("Investment does not belong to this account.");
        }

        investorAccountInvestmentRepository.delete(target);
        log.info("Deleted investorAccountInvestment id={} from investorAccountId={}",
                investmentId, investorAccountId);

        // Trả về danh sách còn lại
        return investorAccountInvestmentRepository
                .findAllByInvestorAccountIdOrderByIdDesc(investorAccountId)
                .stream()
                .map(this::toInvestmentRow)
                .toList();
    }

    /* ── Private helpers ─────────────────────────────────────────── */

    private InvestorAccount findAccount(Long investorAccountId) {
        return investorAccountRepository.findById(investorAccountId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "InvestorAccount not found: id=" + investorAccountId));
    }

    private String resolveProductName(Long productId) {
        if (productId == null) return "N/A";
        return productRepository.findById(productId)
                .map(Product::getProductName)
                .orElse("Unknown Product");
    }

    private BigDecimal calcTotalBalance(Long investorAccountId) {
        return investorAccountInvestmentRepository
                .findAllByInvestorAccountIdOrderByIdDesc(investorAccountId)
                .stream()
                .map(i -> i.getBalance() != null ? i.getBalance() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private InvestorAccountDetailResponse buildAccountDetailResponse(InvestorAccount account) {
        // Product
        Long productId = account.getProductId();
        Product product = productId != null
                ? productRepository.findById(productId).orElse(null) : null;

        // Product Group
        Long productGroupId = product != null ? product.getProductGroupId() : null;
        ProductGroup productGroup = productGroupId != null
                ? productGroupRepository.findById(productGroupId).orElse(null) : null;

        // Fund
        Long fundId = productGroup != null ? productGroup.getFundId() : null;
        Fund fund = fundId != null
                ? fundRepository.findById(fundId).orElse(null) : null;

        return new InvestorAccountDetailResponse(
                fundId,
                fund != null ? fund.getFundName() : null,
                productId,
                product != null ? product.getProductName() : null,
                productGroupId,
                productGroup != null ? productGroup.getProductGroupName() : null,
                account.getCreatedAt() != null ? account.getCreatedAt().toLocalDate() : null,
                account.getStartDate()
        );
    }

    private InvestmentRowResponse toInvestmentRow(InvestorAccountInvestment row) {
        // Investment name
        String name = investmentRepository.findById(row.getInvestmentId())
                .map(Investment::getInvestmentName)
                .orElse("Unknown");

        // Unit price + price date
        BigDecimal price = BigDecimal.ZERO;
        LocalDate priceDate = null;
        if (row.getUnitPriceId() != null) {
            Optional<UnitPrice> up = unitPriceRepository.findById(row.getUnitPriceId());
            if (up.isPresent()) {
                price     = up.get().getUnitPrice();
                priceDate = up.get().getPriceDate();
            }
        }

        return new InvestmentRowResponse(
                row.getId(),
                name,
                row.getStrategy() != null ? row.getStrategy() : BigDecimal.ZERO,
                row.getBalance()  != null ? row.getBalance()  : BigDecimal.ZERO,
                row.getUnits()    != null ? row.getUnits()    : BigDecimal.ZERO,
                price,
                priceDate
        );
    }

    private void validateStartDate(LocalDate date) {
        LocalDate min = LocalDate.of(1900, 1, 1);
        LocalDate today = LocalDate.now();
        if (date.isBefore(min) || date.isAfter(today)) {
            throw new BadRequestException(
                    "The date must be between 01/01/1900 and the current date.");
        }
    }
}
