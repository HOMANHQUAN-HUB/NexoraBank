package com.nexora.bank.customer_service.repository.investor;

import com.nexora.bank.customer_service.entity.investor.InvestorAccountInvestment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InvestorAccountInvestmentRepository extends JpaRepository<InvestorAccountInvestment, Long> {
    List<InvestorAccountInvestment> findAllByInvestorAccountIdOrderByIdDesc(Long investorAccountId);
}