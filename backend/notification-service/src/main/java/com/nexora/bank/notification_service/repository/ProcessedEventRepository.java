package com.nexora.bank.notification_service.repository;

import com.nexora.bank.notification_service.model.ProcessedEvent;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ProcessedEventRepository extends MongoRepository<ProcessedEvent, String> {
}
