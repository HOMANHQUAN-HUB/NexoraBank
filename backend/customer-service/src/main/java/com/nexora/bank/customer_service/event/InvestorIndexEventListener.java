package com.nexora.bank.customer_service.event;

import com.nexora.bank.customer_service.search.InvestorIndexService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class InvestorIndexEventListener {

    private final InvestorIndexService indexService;

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void onInvestorChanged(InvestorChangedEvent event) {
        try {
            indexService.reindexInvestor(event.investorId());
            log.info(
                    "Elasticsearch synchronized investorId={}",
                    event.investorId()
            );
        } catch (Exception e) {
            log.error(
                    "Elasticsearch indexing failed investorId={}",
                    event.investorId(),
                    e
            );
        }
    }
}