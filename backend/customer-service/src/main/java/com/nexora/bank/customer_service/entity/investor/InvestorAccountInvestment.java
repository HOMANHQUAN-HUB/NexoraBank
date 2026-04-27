package com.nexora.bank.customer_service.entity.investor;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "investor_account_investment")
@Getter
@Setter
@NoArgsConstructor
public class InvestorAccountInvestment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false, nullable = false, length = 20)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Column(name = "investment_id", nullable = false, length = 20)
    private Long investmentId;

    @Column(name = "investor_account_id", nullable = false, length = 20)
    private Long investorAccountId;

    @Column(name = "balance", precision = 18, scale = 2)
    private BigDecimal balance;

    @Column(name = "strategy", precision = 8, scale = 6)
    private BigDecimal strategy;

    @Column(name = "units", precision = 8, scale = 6)
    private BigDecimal units;

    @Column(name = "unit_price_id", nullable = false, length = 20)
    private Long unitPriceId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof InvestorAccountInvestment other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
