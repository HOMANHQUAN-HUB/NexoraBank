package com.nexora.bank.notification_service.repository;

import com.nexora.bank.notification_service.model.NotificationLog;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface NotificationLogRepository extends MongoRepository<NotificationLog, String> {
    List<NotificationLog> findByRecipientEmailOrderByCreatedAtDesc(String recipientEmail);
    List<NotificationLog> findByStatus(String status);
}
