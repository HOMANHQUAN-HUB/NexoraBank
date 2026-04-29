package com.nexora.bank.auth_service.dto.message;

public record UserRegisteredMessage(
        String email,
        String username
) {}
