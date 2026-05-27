package com.nexora.bank.customer_service.service;

import com.nexora.bank.customer_service.dto.investorAccount.request.UpdateAccountDetailRequest;
import com.nexora.bank.customer_service.dto.investorAccount.request.UpdateInvestmentStrategiesRequest;
import com.nexora.bank.customer_service.dto.investorAccount.response.InvestmentRowResponse;
import com.nexora.bank.customer_service.dto.investorAccount.response.InvestorAccountDetailResponse;
import com.nexora.bank.customer_service.dto.investorAccount.response.InvestorAccountHeaderResponse;

import java.util.List;

public interface InvestorAccountMaintenanceService {
    InvestorAccountHeaderResponse getHeader(Long investorAccountId);
    List<InvestmentRowResponse> getInvestments(Long investorAccountId);
    InvestorAccountDetailResponse getAccountDetail(Long investorAccountId);
    InvestorAccountDetailResponse updateAccountDetail(Long investorAccountId, UpdateAccountDetailRequest req);
    List<InvestmentRowResponse> updateInvestmentStrategies(Long investorAccountId, UpdateInvestmentStrategiesRequest req);
    List<InvestmentRowResponse> deleteInvestment(Long investorAccountId, Long investmentId);
}
