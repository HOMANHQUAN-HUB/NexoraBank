package com.nexora.bank.customer_service.batch.processor;

import com.nexora.bank.customer_service.batch.exception.InvestorValidationException;
import com.nexora.bank.customer_service.batch.model.InvestorCsvRecord;
import com.nexora.bank.customer_service.batch.model.InvestorOnboardingResult;
import com.nexora.bank.customer_service.entity.investor.Investor;
import com.nexora.bank.customer_service.entity.investor.InvestorAccount;
import com.nexora.bank.customer_service.entity.investor.InvestorAddress;
import com.nexora.bank.customer_service.enums.common.Gender;
import com.nexora.bank.customer_service.enums.common.Status;
import com.nexora.bank.customer_service.enums.investor.ContactMethod;
import com.nexora.bank.customer_service.enums.investor.Title;
import com.nexora.bank.customer_service.repository.investor.InvestorRepository; // adjust package nếu khác
import lombok.RequiredArgsConstructor;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;

/**
 * QUAN TRỌNG: Processor trả về null => Spring Batch tự động BỎ QUA item này
 * (không đưa vào writer, không tính là lỗi job). Ta dùng cách throw
 * InvestorValidationException (skippable) thay vì return null, vì throw
 * cho phép SkipListener bắt được và ghi lại lý do reject - return null thì im lặng mất luôn.
 *
 * Thông báo lỗi để tiếng Anh (không dấu) để tránh vấn đề font/encoding khi
 * file reject-*.csv được mở bằng Excel không đọc UTF-8 mặc định.
 */
@Component
@RequiredArgsConstructor
public class InvestorItemProcessor implements ItemProcessor<InvestorCsvRecord, InvestorOnboardingResult> {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$");
    private static final Pattern TFN_PATTERN = Pattern.compile("^\\d{8,9}$");

    private final InvestorRepository investorRepository; // để check trùng TFN/email nếu cần

    // Đếm số dòng đã xử lý để gắn vào kết quả (phục vụ audit/log)
    private final AtomicInteger lineCounter = new AtomicInteger(0);

    @Override
    public InvestorOnboardingResult process(InvestorCsvRecord row) throws InvestorValidationException {
        int lineNumber = lineCounter.incrementAndGet();
        List<String> errors = new ArrayList<>();

        // ---- 1. Validate bắt buộc / format ----
        requireText(row.getGivenName(), "givenName", errors);
        requireText(row.getSurname(), "surname", errors);
        requireText(row.getEmail(), "email", errors);
        requireText(row.getTfn(), "tfn", errors);

        LocalDate dob = parseDate(row.getDob(), "dob", errors);
        Status status = parseEnum(Status.class, row.getStatus(), "status", errors);
        Title title = parseEnum(Title.class, row.getTitle(), "title", errors);
        Gender gender = parseEnum(Gender.class, row.getGender(), "gender", errors);
        ContactMethod bestContact = parseEnum(ContactMethod.class, row.getBestContactMethod(), "bestContactMethod", errors);
        ContactMethod nextContact = parseEnum(ContactMethod.class, row.getNextContactMethod(), "nextContactMethod", errors);
        Integer retirementAge = parseInt(row.getRetirementAge(), "retirementAge", errors);

        if (StringUtils.hasText(row.getEmail()) && !EMAIL_PATTERN.matcher(row.getEmail()).matches()) {
            errors.add("email has invalid format: " + row.getEmail());
        }
        if (StringUtils.hasText(row.getTfn()) && !TFN_PATTERN.matcher(row.getTfn()).matches()) {
            errors.add("tfn must be 8-9 digits: " + row.getTfn());
        }
        if (dob != null && dob.isAfter(LocalDate.now().minusYears(18))) {
            errors.add("investor must be at least 18 years old (dob=" + row.getDob() + ")");
        }
        if (retirementAge != null && (retirementAge < 18 || retirementAge > 100)) {
            errors.add("retirementAge is invalid: " + retirementAge);
        }

        // ---- 2. Validate nghiệp vụ (business rule) ----
        // Ví dụ: chặn trùng TFN đã tồn tại trong DB (bulk import không nên tạo investor trùng)
        if (StringUtils.hasText(row.getTfn()) && investorRepository.existsByTaxFileNumber(row.getTfn())) {
            errors.add("tfn already exists in the system: " + row.getTfn());
        }

        requireText(row.getStreetName1(), "streetName1", errors);
        requireText(row.getCity(), "city", errors);
        requireText(row.getDistrict(), "district", errors);
        requireText(row.getPostCode(), "postCode", errors);

        if (!errors.isEmpty()) {
            throw new InvestorValidationException(errors);
        }

        // ---- 3. Map sang entity (chỉ chạy khi đã pass toàn bộ validate) ----
        Investor investor = new Investor();
        investor.setGivenName(row.getGivenName().trim());
        investor.setSurname(row.getSurname().trim());
        investor.setDateOfBirth(dob);
        investor.setStatus(status);
        investor.setTitle(title);
        investor.setGender(gender);
        investor.setRetirementAge(retirementAge);
        investor.setTaxFileNumber(row.getTfn().trim());
        investor.setEmail(row.getEmail().trim().toLowerCase());
        investor.setPrimaryPhone(row.getPrimaryPhone());
        investor.setPreferredContactMethod(bestContact);
        investor.setNextBestContactMethod(nextContact);
        investor.setMobile(row.getMobile());
        investor.setSecondaryPhone(row.getSecondPhone());

        InvestorAddress address = new InvestorAddress();
        address.setStreetNumber(row.getStreetNumber());
        address.setStreetName1(row.getStreetName1());
        address.setStreetName2(row.getStreetName2());
        address.setCity(row.getCity());
        address.setPropertyName(row.getPropertyName());
        address.setDistrict(row.getDistrict());
        address.setPostCode(row.getPostCode());
        address.setInvestor(investor);

        InvestorAccount account = null;
        if (StringUtils.hasText(row.getProductId())) {
            account = new InvestorAccount();
            account.setStatus(Status.ACTIVE); // hoặc map riêng nếu CSV có cột status account
            account.setInvestor(investor);
            account.setProductId(Long.valueOf(row.getProductId().trim()));
            if (StringUtils.hasText(row.getAccountStartDate())) {
                account.setStartDate(LocalDate.parse(row.getAccountStartDate().trim()));
            }
        }

        return InvestorOnboardingResult.of(investor, address, account, lineNumber);
    }

    // ---------- helpers ----------

    private void requireText(String value, String field, List<String> errors) {
        if (!StringUtils.hasText(value)) {
            errors.add(field + " is required, currently empty");
        }
    }

    private LocalDate parseDate(String raw, String field, List<String> errors) {
        if (!StringUtils.hasText(raw)) {
            errors.add(field + " is required, currently empty");
            return null;
        }
        try {
            return LocalDate.parse(raw.trim()); // yyyy-MM-dd. Đổi DateTimeFormatter nếu CSV dùng format khác
        } catch (DateTimeParseException e) {
            errors.add(field + " has invalid format (expected yyyy-MM-dd): " + raw);
            return null;
        }
    }

    private Integer parseInt(String raw, String field, List<String> errors) {
        if (!StringUtils.hasText(raw)) {
            errors.add(field + " is required, currently empty");
            return null;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            errors.add(field + " must be an integer: " + raw);
            return null;
        }
    }

    private <E extends Enum<E>> E parseEnum(Class<E> enumClass, String raw, String field, List<String> errors) {
        if (!StringUtils.hasText(raw)) {
            errors.add(field + " is required, currently empty");
            return null;
        }
        try {
            return Enum.valueOf(enumClass, raw.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            errors.add(field + " is invalid: '" + raw + "' (allowed values: "
                    + String.join(",", getEnumNames(enumClass)) + ")");
            return null;
        }
    }

    private <E extends Enum<E>> List<String> getEnumNames(Class<E> enumClass) {
        List<String> names = new ArrayList<>();
        for (E e : enumClass.getEnumConstants()) names.add(e.name());
        return names;
    }
}