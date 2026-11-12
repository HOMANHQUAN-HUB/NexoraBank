package com.nexora.bank.notification_service.common.constants;

public class NotificationExchange {

    public static final String USER_EXCHANGE                 = "nexora.user.exchange";
    public static final String USER_REGISTERED_ROUTING_KEY   = "user.registered";
    public static final String WELCOME_EMAIL_QUEUE           = "nexora.notification.welcome.queue";
    public static final String WELCOME_EMAIL_DLQ             = "nexora.notification.welcome.dlq";
    public static final String WELCOME_EMAIL_DLX             = "nexora.notification.welcome.dlx";
    public static final String WELCOME_EMAIL_DLQ_ROUTING_KEY = "welcome.email.dlq";
}