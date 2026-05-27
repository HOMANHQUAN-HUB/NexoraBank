package com.nexora.bank.customer_service.entity.investor;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "unit_price")
@Getter
@Setter
@NoArgsConstructor
public class UnitPrice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false, nullable = false, length = 20)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Column(name = "investment_id", nullable = false, length = 20)
    private Long investmentId;

    @Column(name = "unit_price", precision = 18, scale = 2, nullable = false)
    private BigDecimal unitPrice;

    // Thêm vào UnitPrice.java
    @Column(name = "price_date")
    private LocalDate priceDate;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UnitPrice other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
