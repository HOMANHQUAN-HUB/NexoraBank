package com.nexora.bank.customer_service.repository.investor;

import com.nexora.bank.customer_service.entity.investor.UnitPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UnitPriceRepository extends JpaRepository<UnitPrice, Long> {

    /**
     * Get the latest unit price for a given investment (max price_date).
     */
    @Query("""
            SELECT u FROM UnitPrice u
            WHERE u.investmentId = :investmentId
              AND u.id = (
                SELECT MAX(u2.id) FROM UnitPrice u2
                WHERE u2.investmentId = :investmentId
              )
            """)
    Optional<UnitPrice> findLatestByInvestmentId(@Param("investmentId") Long investmentId);
}