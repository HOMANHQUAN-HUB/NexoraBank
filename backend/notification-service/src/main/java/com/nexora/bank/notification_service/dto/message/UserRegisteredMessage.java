package com.nexora.bank.notification_service.dto.message;

public record UserRegisteredMessage(
        String eventId,
        String email,
        String username
) {}
