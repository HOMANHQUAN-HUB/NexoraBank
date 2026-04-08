package com.nexora.bank.product_service.entity;

import com.nexora.bank.product_service.entity.common.FullAuditable;
import com.nexora.bank.product_service.entity.discount.SimDiscount;
import com.nexora.bank.product_service.enums.Carrier;
import com.nexora.bank.product_service.enums.SimStatus;
import com.nexora.bank.product_service.enums.Type;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "sims")
@Getter
@Setter
@NoArgsConstructor
public class Sim extends FullAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false, nullable = false)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Column(name = "sim_number", nullable = false, unique = true, length = 10, updatable = false)
    private String simNumber;

    @Column(name = "serial_number", nullable = false, unique = true, length = 20)
    private String serialNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "carrier", nullable = false, length = 20)
    private Carrier carrier;

    @Enumerated(EnumType.STRING)
    @Column(name = "sim_status", nullable = false, length = 20)
    private SimStatus simStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private Type type;

    @Column(name = "price", nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @OneToOne(mappedBy = "sim", fetch = FetchType.LAZY)
    private SimDiscount simDiscount;

    public void softDelete(Long userId) {
        super.softDelete(userId);
        this.simStatus = SimStatus.DEACTIVATED;
    }
}
