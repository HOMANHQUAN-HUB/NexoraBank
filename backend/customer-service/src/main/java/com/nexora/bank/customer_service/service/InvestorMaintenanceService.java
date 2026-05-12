package com.nexora.bank.customer_service.service;

import com.nexora.bank.customer_service.dto.investor.request.UpdateInvestorRequest;
import com.nexora.bank.customer_service.dto.investor.response.AccountRowResponse;
import com.nexora.bank.customer_service.dto.investor.response.InvestorDetailResponse;

import java.util.List;

public interface InvestorMaintenanceService {

    InvestorDetailResponse getInvestorDetail(Long investorId);
    List<AccountRowResponse> getInvestorAccounts(Long investorId);
    InvestorDetailResponse updateInvestor(Long investorId, UpdateInvestorRequest request);
}
