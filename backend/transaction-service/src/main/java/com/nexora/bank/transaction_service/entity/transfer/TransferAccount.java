package com.nexora.bank.transaction_service.entity.transfer;

import com.nexora.bank.transaction_service.entity.common.DateAuditable;
import com.nexora.bank.transaction_service.entity.common.FullAuditable;
import com.nexora.bank.transaction_service.enums.transfer.AccountStatus;
import com.nexora.bank.transaction_service.enums.transfer.AccountType;
import com.nexora.bank.transaction_service.enums.transfer.Currency;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "transfer_account")
@Getter
@Setter
@NoArgsConstructor
public class TransferAccount extends DateAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false, nullable = false)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Column(name = "customer_id", updatable = false, nullable = false)
    private Long customerId;

    @Column(name = "account_number", nullable = false, length = 15, unique = true)
    private String accountNumber;

    @Column(name = "account_name", nullable = false, length = 50)
    private String accountName;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false, length = 10)
    private AccountType accountType;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_status", nullable = false, length = 10)
    private AccountStatus accountStatus;

    @Column(name = "balance", precision = 18, scale = 2, nullable = false)
    private BigDecimal balance;

    @Column(name = "per_transaction_limit", precision = 18, scale = 2, nullable = false)
    private BigDecimal perTransactionLimit;

    @Enumerated(EnumType.STRING)
    @Column(name = "currency", nullable = false, length = 10)
    private Currency currency;

    public boolean isActive() {
        return this.accountStatus == AccountStatus.ACTIVE;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TransferAccount other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
