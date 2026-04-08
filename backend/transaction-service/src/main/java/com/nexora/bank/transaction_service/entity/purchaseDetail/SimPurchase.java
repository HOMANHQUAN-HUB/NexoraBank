package com.nexora.bank.transaction_service.entity.purchaseDetail;

import com.nexora.bank.transaction_service.entity.Purchase;
import com.nexora.bank.transaction_service.enums.Carrier;
import com.nexora.bank.transaction_service.enums.Type;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "sim_purchases")
@Getter
@Setter
@NoArgsConstructor
public class SimPurchase {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    @Setter(AccessLevel.NONE)
    private UUID id;

    @Column(name = "sim_number", nullable = false, unique = true, length = 10, updatable = false)
    private String simNumber;

    @Column(name = "serial_number", nullable = false, unique = true, length = 20)
    private String serialNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "carrier", nullable = false, length = 20)
    private Carrier carrier;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private Type type;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_id")
    private Purchase purchase;

    public static SimPurchase of(String simNumber, String serialNumber, Carrier carrier, Type type) {
        SimPurchase simPurchase = new SimPurchase();

        simPurchase.simNumber = simNumber;
        simPurchase.serialNumber = serialNumber;
        simPurchase.carrier = carrier;
        simPurchase.type = type;

        return simPurchase;
    }
}
