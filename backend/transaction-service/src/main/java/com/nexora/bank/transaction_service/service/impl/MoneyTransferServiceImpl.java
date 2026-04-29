package com.nexora.bank.transaction_service.service.impl;

import com.nexora.bank.transaction_service.dto.customerAccount.request.CustomerTransferRequestDto;
import com.nexora.bank.transaction_service.dto.customerAccount.response.CustomerAccountResponse;
import com.nexora.bank.transaction_service.dto.transfer.request.CreateTransferDetailRequestDto;
import com.nexora.bank.transaction_service.entity.transfer.TransferAccount;
import com.nexora.bank.transaction_service.enums.auditLog.Action;
import com.nexora.bank.transaction_service.enums.auditLog.AuditStatus;
import com.nexora.bank.transaction_service.enums.transfer.Currency;
import com.nexora.bank.transaction_service.enums.transfer.TransferStatus;
import com.nexora.bank.transaction_service.exception.BadRequestException;
import com.nexora.bank.transaction_service.exception.ResourceNotFoundException;
import com.nexora.bank.transaction_service.repository.account.TransferAccountRepository;
import com.nexora.bank.transaction_service.service.AuditLogService;
import com.nexora.bank.transaction_service.service.MoneyTransferService;
import com.nexora.bank.transaction_service.service.TransactionHistoryService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class MoneyTransferServiceImpl implements MoneyTransferService {

    private final TransferAccountRepository transferAccountRepository;
    private final AuditLogService auditLogService;
    private final TransactionHistoryService transactionHistoryService;

    private TransferAccount findAccountById(Long accountId) {
        return transferAccountRepository.findByCustomerId(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + accountId));
    }

    @Override
    @Transactional
    public CustomerAccountResponse transfer(CustomerTransferRequestDto requestDto, Long fromId) {
        Long toId = requestDto.toId();
        BigDecimal amount = requestDto.amount();
        Currency currency = requestDto.currency();

        try {
            if (fromId.equals(toId)) {
                throw new BadRequestException("Id must not be the same");
            }

            Long firstLockId = Math.min(fromId, toId);
            Long secondLockId = Math.max(fromId, toId);

            TransferAccount first = findAccountById(firstLockId);
            TransferAccount second = findAccountById(secondLockId);

            TransferAccount fromTransferAccount = (fromId.equals(firstLockId)) ? first : second;
            TransferAccount toTransferAccount = (toId.equals(firstLockId)) ? first : second;

            if (!(fromTransferAccount.isActive()) || !(toTransferAccount.isActive())) {
                throw new IllegalArgumentException("Account not active.");
            }

            if (!(fromTransferAccount.getCurrency().equals(toTransferAccount.getCurrency()))) {
                throw new IllegalArgumentException("Currencies do not match");
            }

            if (amount.compareTo(fromTransferAccount.getPerTransactionLimit()) > 0) {
                throw new IllegalArgumentException("Amount must be smaller than or equal to " + first.getPerTransactionLimit());
            }

            if (amount.compareTo(BigDecimal.valueOf(10000)) < 0) {
                throw new IllegalArgumentException("Amount must be greater than or equal to 10000");
            }

            fromTransferAccount.setBalance(fromTransferAccount.getBalance().subtract(amount));
            toTransferAccount.setBalance(toTransferAccount.getBalance().add(amount));

            transactionHistoryService.create(
                    new CreateTransferDetailRequestDto(
                            fromId,
                            toId,
                            amount,
                            currency
                    ),
                    TransferStatus.SUCCESSFUL
            );

            return CustomerAccountResponse.builder()
                    .message("Transfer successful")
                    .toId(toId)
                    .amount(amount)
                    .currency(currency)
                    .build();
        } catch (Exception e) {
            auditLogService.log(Action.TRANSFER, fromId, AuditStatus.FAILED,
                    "Failed to transfer money to user id: " + requestDto.toId());
            transactionHistoryService.create(
                    new CreateTransferDetailRequestDto(
                            fromId,
                            toId,
                            amount,
                            currency
                    ),
                    TransferStatus.FAILED
            );
            throw e;
        }
    }
}
