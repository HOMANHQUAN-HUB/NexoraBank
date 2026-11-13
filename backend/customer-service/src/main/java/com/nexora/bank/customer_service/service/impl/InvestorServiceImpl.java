package com.nexora.bank.customer_service.service.impl;

import com.nexora.bank.customer_service.dto.common.PageResponse;
import com.nexora.bank.customer_service.dto.investor.request.CreateInvestorRequest;
import com.nexora.bank.customer_service.dto.investor.request.InvestmentAllocationRequest;
import com.nexora.bank.customer_service.dto.investor.request.InvestorSearchRequestDto;
import com.nexora.bank.customer_service.dto.investor.response.CreateInvestorResponse;
import com.nexora.bank.customer_service.dto.investor.response.InvestorResponseDto;
import com.nexora.bank.customer_service.dto.investor.response.OnboardInvestorsResponse;
import com.nexora.bank.customer_service.entity.investor.*;
import com.nexora.bank.customer_service.enums.common.Gender;
import com.nexora.bank.customer_service.enums.common.Status;
import com.nexora.bank.customer_service.enums.investor.ContactMethod;
import com.nexora.bank.customer_service.enums.investor.Title;
import com.nexora.bank.customer_service.event.InvestorChangedEvent;
import com.nexora.bank.customer_service.exception.ResourceNotFoundException;
import com.nexora.bank.customer_service.mapper.investor.InvestorMapper;
import com.nexora.bank.customer_service.repository.investor.*;
import com.nexora.bank.customer_service.service.InvestorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvestorServiceImpl implements InvestorService {

    private static final BigDecimal HUNDRED = new BigDecimal("100.000000");
    private static final int STRATEGY_SCALE = 6;

    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmssSSS");
    private static final Path ONBOARDING_UPLOAD_DIR = Paths.get("uploads", "investor-onboarding");

    private final InvestorMapper investorMapper;
    private final InvestorRepository investorRepository;
    private final InvestorAddressRepository investorAddressRepository;
    private final InvestorAccountRepository investorAccountRepository;
    private final InvestorAccountInvestmentRepository investorAccountInvestmentRepository;
    private final ProductRepository productRepository;
    private final InvestmentRepository investmentRepository;
    private final UnitPriceRepository unitPriceRepository;
    private final ApplicationEventPublisher eventPublisher;

    // Spring Batch: JobLauncher chạy job, Job là bean investorOnboardingJob khai báo trong
    // InvestorOnboardingBatchConfig. @Qualifier cần thiết nếu context có nhiều Job bean khác.
    private final JobLauncher jobLauncher;
    @Qualifier("investorOnboardingJob")
    private final Job investorOnboardingJob;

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

        eventPublisher.publishEvent(
                new InvestorChangedEvent(investor.getId())
        );

        return new CreateInvestorResponse(
                investor.getId(),
                account.getId(),
                "Investor created successfully."
        );
    }

    @Override
    public OnboardInvestorsResponse onboardInvestorsFromCsv(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new RuntimeException("File CSV trống");
        }
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase().endsWith(".csv")) {
            throw new RuntimeException("Chỉ chấp nhận file .csv");
        }

        // Lưu file upload vào thư mục riêng, đặt tên theo timestamp để không đè file cũ
        // và để mỗi lần gọi là 1 JobInstance mới (tránh JobInstanceAlreadyCompleteException).
        Files.createDirectories(ONBOARDING_UPLOAD_DIR);
        String storedFileName = LocalDateTime.now().format(TS_FORMAT) + "-" + originalFilename;
        Path storedFilePath = ONBOARDING_UPLOAD_DIR.resolve(storedFileName);
        Files.copy(file.getInputStream(), storedFilePath, StandardCopyOption.REPLACE_EXISTING);

        JobParameters jobParameters = new JobParametersBuilder()
                .addString("filePath", storedFilePath.toAbsolutePath().toString())
                .addLocalDateTime("launchedAt", LocalDateTime.now())
                .toJobParameters();

        try {
            JobExecution execution = jobLauncher.run(investorOnboardingJob, jobParameters);
            log.info("Investor onboarding job launched. executionId={}, status={}, file={}",
                    execution.getId(), execution.getStatus(), storedFilePath);

            return new OnboardInvestorsResponse(
                    execution.getId(),
                    execution.getStatus().toString(),
                    storedFilePath.toString()
            );
        } catch (Exception e) {
            // JobExecutionAlreadyRunningException, JobRestartException, JobInstanceAlreadyCompleteException...
            throw new RuntimeException("Không thể launch job onboard investor: " + e.getMessage(), e);
        }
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