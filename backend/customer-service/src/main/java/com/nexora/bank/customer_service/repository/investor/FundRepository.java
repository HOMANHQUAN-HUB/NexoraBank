package com.nexora.bank.customer_service.repository.investor;

import com.nexora.bank.customer_service.entity.investor.Fund;
import com.nexora.bank.customer_service.enums.common.Status;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FundRepository extends JpaRepository<Fund, Long> {

    /**
     * Fetch all ACTIVE funds — used as the root of the product tree query.
     * We pull just the IDs so the service can build the tree via joins.
     */
    List<Fund> findAllByFundStatus(Status status);
}
