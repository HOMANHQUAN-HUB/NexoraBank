package com.nexora.bank.customer_service.entity.investor;

import com.nexora.bank.customer_service.enums.common.Status;
import com.nexora.bank.customer_service.enums.investor.SelectionMethod;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "investment")
@Getter
@Setter
@NoArgsConstructor
public class Investment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false, nullable = false, length = 20)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Column(name = "product_id", nullable = false, length = 20)
    private Long productId;

    @Column(name = "investment_name", nullable = false, length = 100)
    private String investmentName;

    @Enumerated(EnumType.STRING)
    @Column(name = "investment_status", nullable = false)
    private Status investmentStatus;

    @Column(name = "short_code", nullable = false, length = 10)
    private String shortCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "selection_method", nullable = false)
    private SelectionMethod selectionMethod;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Investment other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
