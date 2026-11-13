package com.nexora.bank.customer_service.repository.elasticsearch;

import com.nexora.bank.customer_service.document.InvestorDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InvestorSearchRepository
        extends ElasticsearchRepository<InvestorDocument, Long> {
}