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
    public CustomerAccountResponse transfer(CustomerTransferRequestDto requestDto, Long fromUserId) {
        Long toUserId = requestDto.toUserId();
        BigDecimal amount = requestDto.amount();
        Currency currency = requestDto.currency();

        try {
            if (fromUserId.equals(toUserId)) {
                throw new BadRequestException("Id must not be the same");
            }

            Long firstLockId = Math.min(fromUserId, toUserId);
            Long secondLockId = Math.max(fromUserId, toUserId);

            TransferAccount first = findAccountById(firstLockId);
            TransferAccount second = findAccountById(secondLockId);

            TransferAccount fromTransferAccount = (fromUserId.equals(firstLockId)) ? first : second;
            TransferAccount toTransferAccount = (toUserId.equals(firstLockId)) ? first : second;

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

            // CODE FOR PENDING

            fromTransferAccount.setBalance(fromTransferAccount.getBalance().subtract(amount));
            toTransferAccount.setBalance(toTransferAccount.getBalance().add(amount));

            transactionHistoryService.create(
                    new CreateTransferDetailRequestDto(
                            fromUserId,
                            toUserId,
                            amount,
                            currency
                    ),
                    TransferStatus.SUCCESSFUL
            );

            return CustomerAccountResponse.builder()
                    .build();
        } catch (Exception e) {
            auditLogService.log(Action.TRANSFER, fromUserId, AuditStatus.FAILED,
                    "Failed to transfer money to user id: " + requestDto.toUserId());
            transactionHistoryService.create(
                    new CreateTransferDetailRequestDto(
                            fromUserId,
                            toUserId,
                            amount,
                            currency
                    ),
                    TransferStatus.FAILED
            );
            throw e;
        }
    }
}
