package com.nexora.bank.product_service.repository.discount;

import com.nexora.bank.product_service.entity.discount.SimDiscount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SimDiscountRepository extends JpaRepository<SimDiscount, Long> {

    Optional<SimDiscount> findBySimSimNumber(String simNumber);
}
