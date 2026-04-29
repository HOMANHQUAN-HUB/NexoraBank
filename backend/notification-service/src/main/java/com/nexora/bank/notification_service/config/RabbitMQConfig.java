package com.nexora.bank.notification_service.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static com.nexora.bank.notification_service.common.constants.NotificationExchange.*;

@Configuration
public class RabbitMQConfig {

    @Bean
    public TopicExchange userExchange() {
        return new TopicExchange(USER_EXCHANGE);
    }

    @Bean
    public Queue welcomeQueue() {
        return QueueBuilder.durable(WELCOME_QUEUE)
                .withArgument("x-dead-letter-exchange", "")
                .withArgument("x-dead-letter-routing-key", WELCOME_DLQ)
                .build();
    }

    @Bean
    public Queue welcomeDeadLetterQueue() {
        return QueueBuilder.durable(WELCOME_DLQ).build();
    }

    @Bean
    public Binding welcomeBinding(Queue welcomeQueue, TopicExchange userExchange) {
        return BindingBuilder.bind(welcomeQueue)
                .to(userExchange)
                .with(WELCOME_ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}