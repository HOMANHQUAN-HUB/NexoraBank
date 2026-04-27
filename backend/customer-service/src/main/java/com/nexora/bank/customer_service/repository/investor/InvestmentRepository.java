package com.nexora.bank.customer_service.repository.investor;

import com.nexora.bank.customer_service.entity.investor.Investment;
import com.nexora.bank.customer_service.enums.common.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface InvestmentRepository extends JpaRepository<Investment, Long> {

    /**
     * Search investments by name OR shortCode, filtered by productId and ACTIVE status.
     * Case-insensitive contains search (LIKE %q%).
     */
    @Query("""
            SELECT i FROM Investment i
            WHERE i.productId = :productId
              AND i.investmentStatus = 'ACTIVE'
              AND (
                LOWER(i.investmentName) LIKE LOWER(CONCAT('%', :query, '%'))
                OR LOWER(i.shortCode)   LIKE LOWER(CONCAT('%', :query, '%'))
                OR CAST(i.id AS string) LIKE CONCAT('%', :query, '%')
              )
            """)
    List<Investment> searchByProductAndQuery(
            @Param("productId") Long productId,
            @Param("query") String query
    );

    /**
     * Validate that all given investment IDs belong to the given product and are ACTIVE.
     */
    @Query("""
            SELECT COUNT(i) FROM Investment i
            WHERE i.id IN :ids
              AND i.productId = :productId
              AND i.investmentStatus = 'ACTIVE'
            """)
    long countValidInvestments(
            @Param("ids") List<Long> ids,
            @Param("productId") Long productId
    );
}