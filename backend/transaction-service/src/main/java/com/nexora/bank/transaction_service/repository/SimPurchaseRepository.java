package com.nexora.bank.transaction_service.repository;

import com.nexora.bank.transaction_service.entity.purchaseDetail.SimPurchase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SimPurchaseRepository extends JpaRepository<SimPurchase, UUID> {
}
