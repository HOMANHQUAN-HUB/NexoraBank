package com.nexora.bank.notification_service.consumer;

import com.nexora.bank.notification_service.dto.message.UserRegisteredMessage;
import com.nexora.bank.notification_service.model.ProcessedEvent;
import com.nexora.bank.notification_service.repository.ProcessedEventRepository;
import com.nexora.bank.notification_service.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

import static com.nexora.bank.notification_service.common.constants.NotificationExchange.WELCOME_EMAIL_QUEUE;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserRegisteredConsumer {

    private final EmailService emailService;
    private final ProcessedEventRepository processedEventRepository;

    @RabbitListener(queues = WELCOME_EMAIL_QUEUE, concurrency = "3")
    @Retryable(
            maxAttempts = 3,
            backoff = @Backoff(delay = 1000)
    )
    public void handleUserRegistered(UserRegisteredMessage message) {
        if (processedEventRepository.existsById(message.eventId())) {
            log.info("Event {} already processed, skipping", mes#### c. What is Kafka?

                    **Kafka** is a distributed event streaming platform optimized for high throughput and large-scale data processing, used for collecting logs, clickstream data, and real-time analytics.

                    Key components:

```
            Producer
	 ↓
            Broker
	 ↓
            Topic									                    Failed messages → NACK → Dead Letter Topic
	 ├ Partition 0 → Consumer A ┐                      ↑
	 ├ Partition 1 → Consumer B ┼> Consumer Group → Consumer → Commit Offset → ACK
	 └ Partition 2 → Consumer C ┘
```

```java
            @Slf4j @Configuration public class KafkaProducerConfig {
                @Bean public KafkaTemplate<String, Object> kafkaTemplate(ProducerFactory<String, Object> producerFactory) {
                    return new KafkaTemplate<>(producerFactory);
                }
                // Topic below
            }
```

            - **Producer** is the application that sends messages to Kafka.

    ```java
            public record PolicyLifecycleEvent(String eventId, String policyId, String fromStatus, String toStatus,String actor, Instant occurredAt) {}
            @Component
            @RequiredArgsConstructor
            @Slf4j
            public class PolicyEventPublisher {
                private final KafkaTemplate<String, Object> kafkaTemplate;
                @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
                public void onPolicyStatusChanged(PolicyLifecycleEvent event) {
                    kafkaTemplate.send(POLICY_EVENTS_TOPIC, event.policyId(), event)
                            .whenComplete((result, ex) -> {
                                if (ex != null) log.error("Publish failed. eventId={}", event.eventId(), ex);
                                else log.info("Published to partition={}, offset={}",
                                        result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
                            });
                }
            }
    ```

            - **Broker** is a Kafka server that stores and serves messages.

    **`spring: kafka: bootstrap-servers: localhost:9092`**

            - **Topic** is a logical category where messages are published and stored.

                    **Partition** is a subdivision of a topic that stores messages in an ordered sequence and enables parallel processing.

    ```java
            @Bean public NewTopic userEventsTopic() {
                return TopicBuilder.name(USER_EVENTS_TOPIC)
                        .partitions(3)
                        .replicas(1)
                        .build();
            }
    ```

            - **Consumer Group** is a group of consumers that work together to consume messages from a topic. Each partition is consumed by at most one consumer within the same group.

                    **Consumer** is the application that receives and processes messages from Kafka.

    ```java
            // Consumer 1 (AUDIT_GROUP): Stores audit trail records in PostgreSQL
            @Component
            @RequiredArgsConstructor
            @Slf4j
            public class PolicyAuditConsumer {
                private final AuditLogMapper auditLogMapper;
                @KafkaListener(topics = POLICY_EVENTS_TOPIC, groupId = AUDIT_GROUP, concurrency = "3")
                public void recordAudit(PolicyLifecycleEvent event) {
                    if (auditLogMapper.existsByEventId(event.eventId())) {
                        log.info("Event {} already recorded, skipping", event.eventId());
                        return;
                    }
                    auditLogMapper.insert(AuditLog.from(event));
                }
            }
            // Consumer 2 (ES_INDEXER_GROUP): Indexes events into Elasticsearch
            @Document(indexName = "policy-audit")
            public record PolicyAuditDocument(@Id String id, String policyId, String fromStatus, String toStatus, String actor, Instant occurredAt) {}
            @Component
            @RequiredArgsConstructor
            @Slf4j
            public class PolicyIndexingConsumer {
                private final PolicyAuditRepository repository;
                @KafkaListener(topics = POLICY_EVENTS_TOPIC, groupId = ES_INDEXER_GROUP)
                public void index(PolicyLifecycleEvent event) {
                    repository.save(new PolicyAuditDocument(event.eventId(), event.policyId(), event.fromStatus(), event.toStatus(), event.actor(), event.occurredAt()));
                }
            }
    ```

            - **Commit Offset** is the unique position of a message within a partition, used to track a consumer's progress.sage.eventId());
            return;
        }

        log.info("Received welcome email request for: {}", message.email());
        emailService.sendWelcomeEmail(message.email(), message.username());

        processedEventRepository.save(
                new ProcessedEvent(message.eventId(), "USER_REGISTERED")
        );
        //throw new AmqpRejectAndDontRequeueException("Simulate email failure for DLQ test");
    }
}