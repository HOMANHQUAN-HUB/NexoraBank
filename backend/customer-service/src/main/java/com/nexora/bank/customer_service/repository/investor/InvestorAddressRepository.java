package com.nexora.bank.customer_service.repository.investor;

import com.nexora.bank.customer_service.entity.investor.InvestorAddress;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvestorAddressRepository extends JpaRepository<InvestorAddress, Long> {
}