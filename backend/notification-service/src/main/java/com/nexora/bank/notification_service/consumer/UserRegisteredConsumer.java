package com.nexora.bank.notification_service.consumer;

import com.nexora.bank.notification_service.dto.message.UserRegisteredMessage;
import com.nexora.bank.notification_service.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import static com.nexora.bank.notification_service.common.constants.NotificationExchange.WELCOME_QUEUE;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserRegisteredConsumer {

    private final EmailService emailService;

    @RabbitListener(queues = WELCOME_QUEUE)
    public void handleUserRegistered(UserRegisteredMessage message) {
        log.info("Received welcome email request for: {}", message.email());
        emailService.sendWelcomeEmail(message.email(), message.username());
    }
}