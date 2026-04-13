package com.nexora.bank.auth_service.service;

public interface EmailService {

    void sendWelcomeEmail(String email, String username);
}
