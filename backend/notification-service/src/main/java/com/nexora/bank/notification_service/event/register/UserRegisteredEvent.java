package com.nexora.bank.notification_service.event.register;

public record UserRegisteredEvent(
        String email,
        String username
) {}
