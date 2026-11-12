package com.nexora.bank.auth_service.outbox.publisher;

import com.nexora.bank.auth_service.outbox.entity.OutboxEvent;
import com.nexora.bank.auth_service.outbox.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.nexora.bank.auth_service.common.constants.NotificationExchange.USER_EXCHANGE;
import static com.nexora.bank.auth_service.common.constants.NotificationExchange.USER_REGISTERED_ROUTING_KEY;

@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxPublisher {

    private final OutboxEventRepository outboxEventRepository;
    private final RabbitTemplate rabbitTemplate;

    @Scheduled(fixedDelay = 1000)
    public void publishPendingEvents() {
        List<OutboxEvent> events = outboxEventRepository.findByPublishedFalse();

        for (OutboxEvent event : events) {
            try {
                CorrelationData correlationData = new CorrelationData(event.getId().toString());
                rabbitTemplate.convertAndSend(
                        USER_EXCHANGE,
                        USER_REGISTERED_ROUTING_KEY,
                        event.getPayload(),
                        correlationData
                );
                event.setPublished(true);
                outboxEventRepository.save(event);
            } catch (Exception e) {
                log.error("Failed to publish outbox event {}: {}", event.getId(), e.getMessage());
            }
        }
    }
}
