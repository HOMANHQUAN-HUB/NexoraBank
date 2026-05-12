package com.nexora.bank.customer_service.repository.investor;

import com.nexora.bank.customer_service.entity.investor.InvestorAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InvestorAccountRepository extends JpaRepository<InvestorAccount, Long> {

    List<InvestorAccount> findAllByInvestorIdOrderByIdDesc(Long investorId);
}