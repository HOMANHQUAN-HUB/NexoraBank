package com.nexora.bank.customer_service.controller.investor;

import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/customer/investor/index")
public class InvestorIndexAdminController {

    private final JobLauncher jobLauncher;
    private final Job investorIndexJob;

    public InvestorIndexAdminController(
            JobLauncher jobLauncher,
            @Qualifier("investorIndexJob") Job investorIndexJob
    ) {
        this.jobLauncher = jobLauncher;
        this.investorIndexJob = investorIndexJob;
    }

    @PostMapping("/rebuild")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> rebuild()
            throws Exception {

        JobParameters params = new JobParametersBuilder()
                .addLocalDateTime("launchedAt", LocalDateTime.now())
                .toJobParameters();

        JobExecution execution =
                jobLauncher.run(investorIndexJob, params);

        return ResponseEntity.ok(Map.of(
                "executionId", execution.getId(),
                "status", execution.getStatus().toString()
        ));
    }
}