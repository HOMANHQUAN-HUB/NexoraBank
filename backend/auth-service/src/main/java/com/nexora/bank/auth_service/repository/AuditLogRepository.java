package com.nexora.bank.auth_service.repository;

import com.nexora.bank.auth_service.entity.auditLog.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
}
