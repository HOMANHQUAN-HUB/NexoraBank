package com.nexora.bank.transaction_service.repository.transfer;

import com.nexora.bank.transaction_service.entity.transfer.TransferDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TransferDetailRepository extends JpaRepository<TransferDetail, UUID> {
}
