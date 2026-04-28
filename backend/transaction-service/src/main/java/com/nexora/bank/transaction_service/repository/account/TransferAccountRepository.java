package com.nexora.bank.transaction_service.repository.account;

import com.nexora.bank.transaction_service.entity.transfer.TransferAccount;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TransferAccountRepository extends JpaRepository<TransferAccount, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<TransferAccount> findByCustomerId(Long customerId);
}
