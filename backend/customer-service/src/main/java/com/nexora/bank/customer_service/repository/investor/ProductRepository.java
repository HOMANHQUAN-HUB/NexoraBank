package com.nexora.bank.customer_service.repository.investor;

import com.nexora.bank.customer_service.entity.investor.Product;
import com.nexora.bank.customer_service.enums.common.Status;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findAllByProductGroupIdInAndProductStatus(List<Long> groupIds, Status status);

    boolean existsByIdAndProductStatus(Long id, Status status);
}