package com.nexora.bank.product_service.repository;

import com.nexora.bank.product_service.entity.Sim;
import com.nexora.bank.product_service.projection.SimProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SimRepository extends JpaRepository<Sim, Long> {

    @Query(value = """
        SELECT
            s.id AS id,
            s.simNumber AS simNumber,
            s.serialNumber AS serialNumber,
            s.carrier AS carrier,
            s.simStatus AS simStatus,
            s.type AS type,
            s.price AS price,
            sd.discountPercent AS discountPercent,
            sd.maxDiscountAmount AS maxDiscountAmount,
            sd.startedAt AS startedAt,
            sd.endedAt AS endedAt
        FROM Sim s
        LEFT JOIN s.simDiscount sd
        WHERE s.deletedAt IS NULL
        ORDER BY s.createdAt DESC LIMIT 100
    """
    )
    List<SimProjection> findTop100SimProjections();

    @Query(value = """
        SELECT
            s.id AS id,
            s.simNumber AS simNumber,
            s.serialNumber AS serialNumber,
            s.carrier AS carrier,
            s.simStatus AS simStatus,
            s.type AS type,
            s.price AS price,
            sd.discountPercent AS discountPercent,
            sd.maxDiscountAmount AS maxDiscountAmount,
            sd.startedAt AS startedAt,
            sd.endedAt AS endedAt
        FROM Sim s
        LEFT JOIN s.simDiscount sd
        WHERE s.deletedAt IS NULL
        """,
            countQuery = """
        SELECT COUNT(s)
        FROM Sim s
        WHERE s.deletedAt IS NULL
        """
    )
    Page<SimProjection> findSimProjectionPage(Pageable pageable);

    @Query(value = """
        SELECT
            s.id AS id,
            s.simNumber AS simNumber,
            s.serialNumber AS serialNumber,
            s.carrier AS carrier,
            s.simStatus AS simStatus,
            s.type AS type,
            s.price AS price,
            sd.discountPercent AS discountPercent,
            sd.maxDiscountAmount AS maxDiscountAmount,
            sd.startedAt AS startedAt,
            sd.endedAt AS endedAt
        FROM Sim s
        LEFT JOIN s.simDiscount sd
        WHERE s.id = :id AND s.deletedAt IS NULL
        """
    )
    Optional<SimProjection> findSimProjectionById(@Param("id") Long simId);

    @Query(value = """
        SELECT
            s.id AS id,
            s.simNumber AS simNumber,
            s.serialNumber AS serialNumber,
            s.carrier AS carrier,
            s.simStatus AS simStatus,
            s.type AS type,
            s.price AS price,
            sd.discountPercent AS discountPercent,
            sd.maxDiscountAmount AS maxDiscountAmount,
            sd.startedAt AS startedAt,
            sd.endedAt AS endedAt
        FROM Sim s
        LEFT JOIN s.simDiscount sd
        WHERE s.simNumber = :simNumber AND s.deletedAt IS NULL
        """
    )
    Optional<SimProjection> findSimProjectionBySimNumber(@Param("simNumber") String simNumber);
}
