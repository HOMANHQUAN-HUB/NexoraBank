package com.nexora.bank.customer_service.batch.config;

import com.nexora.bank.customer_service.batch.processor.InvestorIndexProcessor;
import com.nexora.bank.customer_service.batch.reader.InvestorIndexReader;
import com.nexora.bank.customer_service.batch.writer.InvestorIndexWriter;
import com.nexora.bank.customer_service.document.InvestorDocument;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@RequiredArgsConstructor
public class InvestorIndexBatchConfig {

    private final InvestorIndexProcessor processor;
    private final InvestorIndexWriter writer;

    @Bean
    @StepScope
    public ItemReader<Long> investorIndexReader(
            JdbcTemplate jdbcTemplate
    ) {
        return new InvestorIndexReader(jdbcTemplate);
    }

    @Bean
    public Step investorIndexStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            ItemReader<Long> investorIndexReader
    ) {
        return new StepBuilder("investorIndexStep", jobRepository)
                .<Long, InvestorDocument>chunk(100, transactionManager)
                .reader(investorIndexReader)
                .processor(processor)
                .writer(writer)
                .build();
    }

    @Bean
    public Job investorIndexJob(
            JobRepository jobRepository,
            Step investorIndexStep
    ) {
        return new JobBuilder("investorIndexJob", jobRepository)
                .start(investorIndexStep)
                .build();
    }
}