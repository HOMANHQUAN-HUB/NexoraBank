package com.nexora.bank.transaction_service.repository.auditLog;

import com.nexora.bank.transaction_service.entity.auditLog.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
}
