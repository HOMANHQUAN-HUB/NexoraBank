package com.nexora.bank.notification_service.service;

public interface EmailService {

    void sendWelcomeEmail(String email, String username);
}
