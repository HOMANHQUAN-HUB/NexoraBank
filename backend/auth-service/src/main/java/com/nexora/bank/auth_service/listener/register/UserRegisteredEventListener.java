package com.nexora.bank.auth_service.listener.register;

import com.nexora.bank.auth_service.common.constants.NotificationExchange;
import com.nexora.bank.auth_service.dto.message.UserRegisteredMessage;
import com.nexora.bank.auth_service.event.register.UserRegisteredEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserRegisteredEventListener {

    private final RabbitTemplate rabbitTemplate;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onUserRegistered(UserRegisteredEvent event) {
        log.info("Publishing welcome email event for: {}", event.email());

        UserRegisteredMessage message = new UserRegisteredMessage(
                event.email(),
                event.username()
        );

        rabbitTemplate.convertAndSend(
                NotificationExchange.USER_EXCHANGE,       // exchange name
                NotificationExchange.WELCOME_ROUTING_KEY, // routing key
                message
        );
    }
}