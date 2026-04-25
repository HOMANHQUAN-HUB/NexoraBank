package com.nexora.bank.customer_service.service;

import com.nexora.bank.customer_service.enums.auditLog.Action;
import com.nexora.bank.customer_service.enums.auditLog.AuditStatus;

public interface AuditLogService {

    void log(Action action, Long targetId, AuditStatus auditStatus, String message);
}
