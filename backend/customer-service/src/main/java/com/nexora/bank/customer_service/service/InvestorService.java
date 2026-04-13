package com.nexora.bank.customer_service.service;

import com.nexora.bank.customer_service.dto.common.PageResponse;
import com.nexora.bank.customer_service.dto.investor.request.InvestorSearchRequestDto;
import com.nexora.bank.customer_service.dto.investor.response.InvestorResponseDto;
import org.springframework.data.domain.Pageable;

public interface InvestorService {

    PageResponse<InvestorResponseDto> getPage(InvestorSearchRequestDto filter, Pageable pageable);
}
