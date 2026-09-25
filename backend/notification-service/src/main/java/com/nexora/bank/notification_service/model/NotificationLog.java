package com.nexora.bank.notification_service.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "notification_logs")
public class NotificationLog {

    @Id
    private String id;

    private String recipientEmail;
    private String type;           // WELCOME_EMAIL, OTP, ALERT...
    private String status;         // SENT, FAILED
    private String errorMessage;
    private int attemptCount;
    private Instant createdAt;
    private Instant sentAt;
}