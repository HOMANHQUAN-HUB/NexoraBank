package com.nexora.bank.customer_service.repository.investor;

import com.nexora.bank.customer_service.entity.investor.InvestorAddress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InvestorAddressRepository extends JpaRepository<InvestorAddress, Long> {

    Optional<InvestorAddress> findByInvestorId(Long investorId);
}