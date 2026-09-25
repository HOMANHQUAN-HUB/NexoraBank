package com.nexora.bank.customer_service.repository.investor;

import com.nexora.bank.customer_service.entity.investor.Investor;
import com.nexora.bank.customer_service.enums.common.Status;
import com.nexora.bank.customer_service.projection.investor.InvestorProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public interface InvestorRepository extends JpaRepository<Investor, Long> {

    @Query(value = """
            SELECT
                i.id                                        AS id,
                i.givenName                                 AS givenName,
                i.surname                                   AS surname,
                i.status                                    AS status,
                i.dateOfBirth                               AS dateOfBirth,
                i.email                                     AS email,
                ia.postCode                                 AS postCode,
                SUM(CASE WHEN acc.status = 'ACTIVE'
                    THEN 1 ELSE 0 END)                      AS activeAccountCount
            FROM Investor i
            LEFT JOIN i.investorAddress ia
            LEFT JOIN i.investorAccounts acc
            WHERE (:investorId   IS NULL OR i.id = :investorId)
              AND (:investorName IS NULL OR LOWER(CONCAT(i.givenName, ' ', i.surname))
                                           LIKE LOWER(CONCAT('%', :investorName, '%')))
              AND (:status       IS NULL OR i.status = :status)
              AND (:accountId    IS NULL OR acc.id = :accountId)
              AND (:dobFrom      IS NULL OR i.dateOfBirth >= :dobFrom)
              AND (:dobTo        IS NULL OR i.dateOfBirth <= :dobTo)
              AND (:email        IS NULL OR LOWER(i.email)
                                           LIKE LOWER(CONCAT('%', :email, '%')))
              AND (:postCode     IS NULL OR ia.postCode = :postCode)
              AND (:activeOnly   = false   OR acc.status = 'ACTIVE')
            GROUP BY
                i.id, i.givenName, i.surname, i.status,
                i.dateOfBirth, i.email, ia.postCode
            """,
            countQuery = """
            SELECT COUNT(DISTINCT i.id)
            FROM Investor i
            LEFT JOIN i.investorAddress ia
            LEFT JOIN i.investorAccounts acc
            WHERE (:investorId   IS NULL OR i.id = :investorId)
              AND (:investorName IS NULL OR LOWER(CONCAT(i.givenName, ' ', i.surname))
                                           LIKE LOWER(CONCAT('%', :investorName, '%')))
              AND (:status       IS NULL OR i.status = :status)
              AND (:accountId    IS NULL OR acc.id = :accountId)
              AND (:dobFrom      IS NULL OR i.dateOfBirth >= :dobFrom)
              AND (:dobTo        IS NULL OR i.dateOfBirth <= :dobTo)
              AND (:email        IS NULL OR LOWER(i.email)
                                           LIKE LOWER(CONCAT('%', :email, '%')))
              AND (:postCode     IS NULL OR ia.postCode = :postCode)
              AND (:activeOnly   = false   OR acc.status = 'ACTIVE')
            """
    )
    Page<InvestorProjection> findInvestorPage(
            @Param("investorId")   Long investorId,
            @Param("investorName") String investorName,
            @Param("status")       Status status,
            @Param("accountId")    Long accountId,
            @Param("dobFrom")      LocalDate dobFrom,
            @Param("dobTo")        LocalDate dobTo,
            @Param("email")        String email,
            @Param("postCode")     String postCode,
            @Param("activeOnly")   boolean activeOnly,
            Pageable pageable
    );

    boolean existsByTaxFileNumber(String taxFileNumber);
}
