package com.nexora.bank.transaction_service.listener;

import com.nexora.bank.transaction_service.event.MoneyTransferredEvent;
import com.nexora.bank.transaction_service.service.TransactionHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class TransactionEventListener {

    private final TransactionHistoryService transactionHistoryService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(MoneyTransferredEvent event) {
        transactionHistoryService.create(event);
    }
}