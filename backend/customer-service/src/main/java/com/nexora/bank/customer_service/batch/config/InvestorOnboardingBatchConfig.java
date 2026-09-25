package com.nexora.bank.customer_service.batch.config;

import com.nexora.bank.customer_service.batch.exception.InvestorValidationException;
import com.nexora.bank.customer_service.batch.listener.InvestorSkipListener;
import com.nexora.bank.customer_service.batch.model.InvestorCsvRecord;
import com.nexora.bank.customer_service.batch.model.InvestorOnboardingResult;
import com.nexora.bank.customer_service.batch.processor.InvestorItemProcessor;
import com.nexora.bank.customer_service.batch.writer.InvestorOnboardingWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.parameters.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.infrastructure.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.infrastructure.item.file.transform.DelimitedLineTokenizer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Spring Batch 5 (Spring Boot 3.x) - không còn JobBuilderFactory/StepBuilderFactory,
 * dùng trực tiếp JobRepository + PlatformTransactionManager do Boot autoconfigure sẵn.
 */
@Configuration
@RequiredArgsConstructor
public class InvestorOnboardingBatchConfig {

    private static final int CHUNK_SIZE = 100; // 1000+ record -> commit mỗi 100 dòng, cân bằng throughput/memory
    private static final int SKIP_LIMIT = 5000; // trần số record được phép reject trước khi FAIL cả job

    private final InvestorItemProcessor investorItemProcessor;
    private final InvestorOnboardingWriter investorOnboardingWriter;
    private final InvestorSkipListener investorSkipListener;

    @Bean
    @StepScope // BẮT BUỘC: cho phép late-binding #{jobParameters['filePath']} - bean chỉ tạo
    // khi step thực sự chạy, lúc đó JobParameters mới có giá trị thật
    public FlatFileItemReader<InvestorCsvRecord> investorCsvReader(
            @Value("#{jobParameters['filePath']}") String filePath
    ) {
        BeanWrapperFieldSetMapper<InvestorCsvRecord> fieldSetMapper = new BeanWrapperFieldSetMapper<>();
        fieldSetMapper.setTargetType(InvestorCsvRecord.class);

        return new FlatFileItemReaderBuilder<InvestorCsvRecord>()
                .name("investorCsvReader")
                .resource(new FileSystemResource(filePath)) // đường dẫn file upload, truyền qua JobParameters lúc launch
                .linesToSkip(1) // bỏ header
                .delimited()
                .names("givenName", "surname", "dob", "status", "title", "gender",
                        "retirementAge", "tfn", "email", "primaryPhone",
                        "bestContactMethod", "nextContactMethod", "mobile", "secondPhone",
                        "streetNumber", "streetName1", "streetName2", "city",
                        "propertyName", "district", "postCode",
                        "productId", "accountStartDate")
                .fieldSetMapper(fieldSetMapper)
                .strict(true) // fail sớm nếu số cột không khớp header, tránh map lệch âm thầm
                .build();
    }

    @Bean
    public Step investorOnboardingStep(JobRepository jobRepository,
                                       PlatformTransactionManager transactionManager,
                                       FlatFileItemReader<InvestorCsvRecord> investorCsvReader) {
        return new StepBuilder("investorOnboardingStep", jobRepository)
                .<InvestorCsvRecord, InvestorOnboardingResult>chunk(CHUNK_SIZE, transactionManager)
                .reader(investorCsvReader)
                .processor(investorItemProcessor)
                .writer(investorOnboardingWriter)
                .faultTolerant()
                .skip(InvestorValidationException.class) // chỉ skip lỗi validate, KHÔNG skip mọi Exception
                .skipLimit(SKIP_LIMIT)
                .listener(investorSkipListener)
                // Chạy đơn luồng: API multi-thread cũ (taskExecutor trên StepBuilder) đã bị
                // deprecated ở Spring Batch 6.0, thay bằng cơ chế "local chunking" mới
                // (ChunkTaskExecutorItemWriter) nhưng còn nhiều bug mở tính đến bản 6.0.x
                // (StepScope không propagate đúng sang worker thread, BatchStatus sai khi write fail).
                // Với volume ~1000-vài nghìn investor, single-thread + chunk 100 là đủ nhanh,
                // không đáng đánh đổi lấy 1 API còn chưa ổn định.
                .build();
    }

    @Bean
    public Job investorOnboardingJob(JobRepository jobRepository, Step investorOnboardingStep) {
        return new JobBuilder("investorOnboardingJob", jobRepository)
                .incrementer(new RunIdIncrementer()) // cho phép chạy lại job nhiều lần (mỗi lần 1 file khác)
                .start(investorOnboardingStep)
                .build();
    }
}