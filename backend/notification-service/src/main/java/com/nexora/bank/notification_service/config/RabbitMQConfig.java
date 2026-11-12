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
    public Binding welcomeEmailBinding(Queue welcomeEmailQueue, TopicExchange userExchange) {
        return BindingBuilder.bind(welcomeEmailQueue)
                .to(userExchange)
                .with(USER_REGISTERED_ROUTING_KEY);
    }

    @Bean
    public Queue welcomeEmailQueue() {
        return QueueBuilder.durable(WELCOME_EMAIL_QUEUE)
                .withArgument("x-dead-letter-exchange", WELCOME_EMAIL_DLX)
                .withArgument("x-dead-letter-routing-key", WELCOME_EMAIL_DLQ_ROUTING_KEY)
                .build();
    }

    @Bean
    public DirectExchange welcomeDlxExchange() {
        return new DirectExchange(WELCOME_EMAIL_DLX);
    }

    @Bean
    public Queue welcomeEmailDeadLetterQueue() {
        return QueueBuilder.durable(WELCOME_EMAIL_DLQ).build();
    }

    @Bean
    public Binding welcomeEmailDlqBinding(Queue welcomeEmailDeadLetterQueue, DirectExchange welcomeDlxExchange) {
        return BindingBuilder.bind(welcomeEmailDeadLetterQueue)
                .to(welcomeDlxExchange)
                .with(WELCOME_EMAIL_DLQ_ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}