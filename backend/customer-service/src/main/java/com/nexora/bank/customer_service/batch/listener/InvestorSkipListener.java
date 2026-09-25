package com.nexora.bank.customer_service.batch.listener;

import com.nexora.bank.customer_service.batch.exception.InvestorValidationException;
import com.nexora.bank.customer_service.batch.model.InvestorCsvRecord;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.annotation.BeforeStep;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.core.listener.SkipListener;
import org.springframework.stereotype.Component;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Bắt mọi item bị skip do InvestorValidationException (khai báo ở StepBuilder,
 * xem BatchConfig) và ghi ra file reject-<timestamp>.csv để business xem lại,
 * đồng thời log để theo dõi qua ELK/CloudWatch nếu có.
 *
 * Đây chính là phần "rejecting and tracking invalid records" trong CV.
 */
@Slf4j
@Component
public class InvestorSkipListener implements SkipListener<InvestorCsvRecord, Object> {

    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmssSSS");

    private final AtomicInteger skippedCount = new AtomicInteger(0);
    private Path rejectFilePath;

    // Bean này là singleton (không @StepScope) nên field rejectFilePath sống suốt vòng đời app -
    // phải reset lại + tạo file MỚI mỗi khi 1 step MỚI bắt đầu, tránh mọi lần chạy job
    // dồn hết vào file reject của lần chạy đầu tiên.
    @BeforeStep
    public void beforeStep(StepExecution stepExecution) {
        skippedCount.set(0);
        rejectFilePath = null; // lazy tạo lại ở writeRejectLine() khi có dòng đầu tiên bị reject
    }

    @Override
    public void onSkipInProcess(InvestorCsvRecord item, Throwable t) {
        skippedCount.incrementAndGet();
        String reason = (t instanceof InvestorValidationException ve)
                ? String.join(" | ", ve.getErrors())
                : t.getMessage();

        log.warn("Investor row rejected. tfn={}, email={}, reason={}",
                item.getTfn(), item.getEmail(), reason);

        writeRejectLine(item, reason);
    }

    @Override
    public void onSkipInRead(Throwable t) {
        // Lỗi ở tầng đọc file (sai số cột, encoding...) - hiếm khi xảy ra
        // vì InvestorCsvRecord toàn String, nhưng vẫn log phòng trường hợp file hỏng.
        skippedCount.incrementAndGet();
        log.error("Skip while reading CSV line: {}", t.getMessage());
    }

    @Override
    public void onSkipInWrite(Object item, Throwable t) {
        // Lỗi khi ghi DB (vd deadlock, constraint) sau khi đã pass validate -
        // khác bản chất với lỗi validate nên tách log riêng để dễ điều tra.
        skippedCount.incrementAndGet();
        log.error("Skip while writing to DB, item already passed validation: {}", t.getMessage());
    }

    public int getSkippedCount() {
        return skippedCount.get();
    }

    private void writeRejectLine(InvestorCsvRecord item, String reason) {
        try {
            if (rejectFilePath == null) {
                String fileName = "reject-" + LocalDateTime.now().format(TS_FORMAT) + ".csv";
                rejectFilePath = Paths.get("batch-output", fileName);
                rejectFilePath.getParent().toFile().mkdirs();
                try (PrintWriter header = new PrintWriter(new FileWriter(rejectFilePath.toFile()))) {
                    header.println("givenName,surname,email,tfn,reason");
                }
                // In rõ absolute path ra log NGAY LÚC TẠO FILE - đây là dòng bị thiếu ở bản trước,
                // khiến không biết tìm file reject ở đâu.
                log.info("Reject file created at: {}", rejectFilePath.toAbsolutePath());
            }
            try (PrintWriter writer = new PrintWriter(new FileWriter(rejectFilePath.toFile(), true))) {
                writer.printf("%s,%s,%s,%s,\"%s\"%n",
                        safe(item.getGivenName()), safe(item.getSurname()),
                        safe(item.getEmail()), safe(item.getTfn()),
                        reason.replace("\"", "'"));
            }
        } catch (IOException e) {
            log.error("Không thể ghi reject file: {}", e.getMessage());
        }
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }
}