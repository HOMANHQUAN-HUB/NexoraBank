package com.nexora.bank.customer_service.entity.investor;

import com.nexora.bank.customer_service.enums.common.Status;
import com.nexora.bank.customer_service.enums.investor.ProductType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "product")
@Getter
@Setter
@NoArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false, nullable = false, length = 20)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Column(name = "product_group_id", nullable = false, length = 20)
    private Long productGroupId;

    @Column(name = "product_name", nullable = false, length = 100)
    private String productName;

    @Enumerated(EnumType.STRING)
    @Column(name = "product_type", nullable = false)
    private ProductType productType;

    @Enumerated(EnumType.STRING)
    @Column(name = "product_status", nullable = false)
    private Status productStatus;

    @Column(name = "short_code", nullable = false, length = 10)
    private String shortCode;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
