package com.nexora.bank.auth_service.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class RabbitMQConfig {

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                         MessageConverter messageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        // Publisher Confirm
        template.setConfirmCallback(
                (correlationData, ack, cause) -> {
                    if (ack) {
                        log.info("RabbitMQ publish confirmed. messageId={}", correlationData != null ? correlationData.getId() : null);
                    } else {
                        log.error("RabbitMQ publish failed. messageId={}, cause={}", correlationData != null ? correlationData.getId() : null, cause);
                    }
                }
        );
        // Publisher Return
        template.setReturnsCallback(returned -> {
            log.error("RabbitMQ message was not routed. " + "exchange={}, routingKey={}, replyCode={}, message={}",
                    returned.getExchange(), returned.getRoutingKey(), returned.getReplyCode(), returned.getMessage()
            );
        });
        return template;
    }
}