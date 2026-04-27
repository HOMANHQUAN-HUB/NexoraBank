package com.nexora.bank.customer_service.entity.investor;

import com.nexora.bank.customer_service.enums.common.Status;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "product_group")
@Getter
@Setter
@NoArgsConstructor
public class ProductGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false, nullable = false, length = 20)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Column(name = "fund_id", nullable = false, length = 20)
    private Long fundId;

    @Column(name = "product_group_name", nullable = false, length = 100)
    private String productGroupName;

    @Enumerated(EnumType.STRING)
    @Column(name = "product_status", nullable = false)
    private Status productStatus;

    @Column(name = "short_code", nullable = false, length = 10)
    private String shortCode;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProductGroup other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
