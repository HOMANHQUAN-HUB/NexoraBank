package com.nexora.bank.auth_service.event.register;

public record UserRegisteredEvent(
        String eventId,
        String email,
        String username
) {}
