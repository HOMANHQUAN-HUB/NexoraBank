package com.nexora.bank.customer_service.client.dto.user.request;

public record CreateAccountRequestDto(
        String username,
        String password,
        String email,
        Long userProfileId
) {}