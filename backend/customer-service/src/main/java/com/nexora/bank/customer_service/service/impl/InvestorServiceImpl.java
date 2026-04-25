package com.nexora.bank.customer_service.service.impl;

import com.nexora.bank.customer_service.dto.common.PageResponse;
import com.nexora.bank.customer_service.dto.investor.request.InvestorSearchRequestDto;
import com.nexora.bank.customer_service.dto.investor.response.InvestorResponseDto;
import com.nexora.bank.customer_service.mapper.investor.InvestorMapper;
import com.nexora.bank.customer_service.repository.investor.InvestorRepository;
import com.nexora.bank.customer_service.service.InvestorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvestorServiceImpl implements InvestorService {

    private final InvestorMapper investorMapper;
    private final InvestorRepository investorRepository;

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
}
