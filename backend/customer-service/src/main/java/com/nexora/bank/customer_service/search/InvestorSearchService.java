package com.nexora.bank.customer_service.search;

import com.nexora.bank.customer_service.document.InvestorDocument;
import com.nexora.bank.customer_service.dto.investor.request.InvestorSearchRequestDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InvestorSearchService {

    private final ElasticsearchOperations operations;

    public Page<InvestorDocument> search(
            InvestorSearchRequestDto filter,
            Pageable pageable
    ) {
        NativeQuery query = NativeQuery.builder()
                .withQuery(q -> q.bool(b -> {

                    if (filter.investorId() != null) {
                        b.filter(f -> f.term(t -> t
                                .field("investorId")
                                .value(filter.investorId())));
                    }

                    if (filter.investorName() != null
                            && !filter.investorName().isBlank()) {
                        b.must(m -> m.match(mt -> mt
                                .field("fullName")
                                .query(filter.investorName())));
                    }

                    if (filter.status() != null) {
                        b.filter(f -> f.term(t -> t
                                .field("status")
                                .value(filter.status().name())));
                    }

                    if (filter.accountId() != null) {
                        b.filter(f -> f.term(t -> t
                                .field("accountIds")
                                .value(filter.accountId())));
                    }

                    if (filter.email() != null
                            && !filter.email().isBlank()) {
                        b.filter(f -> f.term(t -> t
                                .field("email")
                                .value(filter.email())));
                    }

                    if (filter.postCode() != null
                            && !filter.postCode().isBlank()) {
                        b.filter(f -> f.term(t -> t
                                .field("postCode")
                                .value(filter.postCode())));
                    }

                    if (filter.dobFrom() != null
                            || filter.dobTo() != null) {
                        b.filter(f -> f.range(r -> r
                                .date(d -> {
                                    d.field("dateOfBirth");

                                    if (filter.dobFrom() != null) {
                                        d.gte(
                                                filter.dobFrom().toString()
                                        );
                                    }

                                    if (filter.dobTo() != null) {
                                        d.lte(
                                                filter.dobTo().toString()
                                        );
                                    }

                                    return d;
                                })));
                    }

                    if (filter.activeOnly()) {
                        b.filter(f -> f.term(t -> t
                                .field("hasActiveAccount")
                                .value(true)));
                    }

                    return b;
                }))
                .withPageable(pageable)
                .build();

        SearchHits<InvestorDocument> hits =
                operations.search(query, InvestorDocument.class);

        List<InvestorDocument> documents = hits.getSearchHits()
                .stream()
                .map(SearchHit::getContent)
                .toList();

        return new PageImpl<>(
                documents,
                pageable,
                hits.getTotalHits()
        );
    }
}