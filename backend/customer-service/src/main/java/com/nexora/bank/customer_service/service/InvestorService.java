package com.nexora.bank.customer_service.service;

import com.nexora.bank.customer_service.dto.common.PageResponse;
import com.nexora.bank.customer_service.dto.investor.request.CreateInvestorRequest;
import com.nexora.bank.customer_service.dto.investor.request.InvestorSearchRequestDto;
import com.nexora.bank.customer_service.dto.investor.response.CreateInvestorResponse;
import com.nexora.bank.customer_service.dto.investor.response.InvestorResponseDto;
import com.nexora.bank.customer_service.dto.investor.response.OnboardInvestorsResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface InvestorService {

    PageResponse<InvestorResponseDto> getPage(InvestorSearchRequestDto filter, Pageable pageable);
    CreateInvestorResponse createInvestor(CreateInvestorRequest req);

    /**
     * Nhận file CSV, lưu tạm rồi launch investorOnboardingJob (Spring Batch)
     * để onboard hàng loạt investor. Trả về ngay jobId + trạng thái (job chạy đồng bộ).
     */
    OnboardInvestorsResponse onboardInvestorsFromCsv(MultipartFile file) throws IOException;
}