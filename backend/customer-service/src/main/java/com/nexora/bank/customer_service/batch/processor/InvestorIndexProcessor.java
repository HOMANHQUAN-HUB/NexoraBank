package com.nexora.bank.customer_service.batch.processor;

import com.nexora.bank.customer_service.document.InvestorDocument;
import com.nexora.bank.customer_service.search.InvestorIndexRow;
import com.nexora.bank.customer_service.search.InvestorIndexService;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InvestorIndexProcessor
        implements ItemProcessor<Long, InvestorDocument> {

    private final InvestorIndexService indexService;

    @Override
    public InvestorDocument process(Long investorId) {
        InvestorIndexRow row = indexService.loadRow(investorId);

        if (row == null) {
            return null;
        }

        return indexService.toDocument(row);
    }
}