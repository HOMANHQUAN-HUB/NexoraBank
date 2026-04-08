package com.nexora.bank.transaction_service.entity;

import com.nexora.bank.transaction_service.entity.common.FullAuditable;
import com.nexora.bank.transaction_service.enums.TransactionStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "purchases")
@Getter
@Setter
@NoArgsConstructor
public class Purchase extends FullAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    @Setter(AccessLevel.NONE)
    private UUID id;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "discount_percent", precision = 5, scale = 2)
    private BigDecimal discountPercent;

    @Column(name = "max_discount_amount", precision = 12, scale = 2)
    private BigDecimal maxDiscountAmount;

    @Column(name = "final_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal finalAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_status", nullable = false, length = 20)
    private TransactionStatus transactionStatus;

    public static Purchase of(Long customerId, BigDecimal unitPrice, BigDecimal discountPercent, BigDecimal maxDiscountAmount, BigDecimal finalAmount) {
        Purchase purchase = new Purchase();

        purchase.customerId = customerId;
        purchase.unitPrice = unitPrice;
        purchase.discountPercent = discountPercent;
        purchase.maxDiscountAmount = maxDiscountAmount;
        purchase.finalAmount = finalAmount;
        purchase.transactionStatus = TransactionStatus.SUCCESSFUL;

        return purchase;
    }
}
