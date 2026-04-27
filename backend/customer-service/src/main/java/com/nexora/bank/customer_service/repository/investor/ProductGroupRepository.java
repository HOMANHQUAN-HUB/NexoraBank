package com.nexora.bank.customer_service.repository.investor;

import com.nexora.bank.customer_service.entity.investor.ProductGroup;
import com.nexora.bank.customer_service.enums.common.Status;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductGroupRepository extends JpaRepository<ProductGroup, Long> {

    List<ProductGroup> findAllByFundIdInAndProductStatus(List<Long> fundIds, Status status);
}