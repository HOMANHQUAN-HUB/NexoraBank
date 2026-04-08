package com.nexora.bank.transaction_service.repository;

import com.nexora.bank.transaction_service.entity.Purchase;
import com.nexora.bank.transaction_service.projection.PurchaseProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PurchaseRepository extends JpaRepository<Purchase, UUID> {

    //List<PurchaseProjection> findTop100SimPurchaseProjections();

    //Page<PurchaseProjection> findSimPurchaseProjectionPage(Pageable pageable, @Param("id") Long userId);
    //Page<PurchaseProjection> findSimPurchaseProjectionPageForCustomer(Pageable pageable, @Param("id") Long userId);
}
