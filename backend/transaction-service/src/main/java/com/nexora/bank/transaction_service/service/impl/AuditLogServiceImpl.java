package com.nexora.bank.transaction_service.service.impl;

import com.nexora.bank.transaction_service.entity.auditLog.AuditLog;
import com.nexora.bank.transaction_service.enums.auditLog.Action;
import com.nexora.bank.transaction_service.enums.auditLog.AuditStatus;
import com.nexora.bank.transaction_service.repository.auditLog.AuditLogRepository;
import com.nexora.bank.transaction_service.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(Action action, Long targetId, AuditStatus auditStatus, String message) {
        AuditLog audit = new AuditLog();

        audit.setAction(action);
        audit.setTargetId(targetId);
        audit.setAuditStatus(auditStatus);
        audit.setMessage(message);

        auditLogRepository.save(audit);
    }
}
