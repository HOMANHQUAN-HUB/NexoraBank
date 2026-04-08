package com.nexora.bank.auth_service.service;

import com.nexora.bank.auth_service.enums.Action;
import com.nexora.bank.auth_service.enums.AuditStatus;

public interface AuditLogService {

    void log(Action action, Long targetId, AuditStatus auditStatus, String message);
}
