package com.nexora.bank.notification_service.service.impl;

import com.nexora.bank.notification_service.model.NotificationLog;
import com.nexora.bank.notification_service.repository.NotificationLogRepository;
import com.nexora.bank.notification_service.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.http.MediaType;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.retry.support.RetrySynchronizationManager;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@Service
@RequiredArgsConstructor
@ConfigurationProperties(prefix = "app.email")
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final RestClient.Builder restClientBuilder;
    private final NotificationLogRepository notificationLogRepository;
    private String fromEmail;
    private String fromName;
    private String apiKey;

    /**
     * Explanation of current @Retryable
     * - maxAttempts: Up to 3 attempts (2 retries).
     * - backoff: First retry waits 2 seconds; second retry waits 2s × 2 = 4 seconds.
     * - retryFor: Retries are triggered only when a MessagingException is thrown.
     */
    @Retryable(
            maxAttempts = 3,
            backoff = @Backoff(delay = 2000, multiplier = 2),
            retryFor = { RuntimeException.class },
            noRetryFor = { HttpClientErrorException.class } // 4xx: sai api-key, sender chưa verify... retry vô ích
    )
    @Override
    public void sendWelcomeEmail(String email, String username) {
        int attempt = currentAttemptNumber();

        log.info("[Thread: {}] Starting to send welcome email to {} (attempt {})",
                Thread.currentThread().getName(), email, attempt);

        try {
            RestClient client = restClientBuilder
                    .baseUrl("https://api.brevo.com/v3")
                    .defaultHeader("api-key", apiKey)
                    .build();

            Map<?, ?> response = client.post()
                    .uri("/smtp/email")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "sender", Map.of("name", fromName, "email", fromEmail),
                            "to", List.of(Map.of("email", email)),
                            "subject", "Welcome to NexoraBank",
                            "htmlContent", buildWelcomeEmailContent(username)
                    ))
                    .retrieve()
                    .body(Map.class);

            log.info("[Thread: {}] Welcome email accepted by Brevo for {} (messageId={})",
                    Thread.currentThread().getName(), email,
                    response != null ? response.get("messageId") : null);

            saveLog(email, "SENT", null, attempt);

        } catch (HttpClientErrorException e) {
            // 4xx: log body của Brevo để biết lý do, không retry
            log.error("[Thread: {}] Brevo rejected request for {}: {} {}",
                    Thread.currentThread().getName(), email, e.getStatusCode(), e.getResponseBodyAsString());
            throw e;
        } catch (RuntimeException e) {
            // ResourceAccessException, HttpServerErrorException... -> để Spring Retry retry
            log.error("[Thread: {}] Failed to send welcome email to {} (attempt {}): {}",
                    Thread.currentThread().getName(), email, attempt, e.getMessage());
            throw e;
        }
    }
    /*
    @Retryable(
            maxAttempts = 3,
            backoff = @Backoff(delay = 2000, multiplier = 2),
            retryFor = { RuntimeException.class }
    )
    @Override
    public void sendWelcomeEmail(String email, String username) {
        int attempt = currentAttemptNumber();

        log.info("[Thread: {}] Starting to send welcome email to {} (attempt {})",
                Thread.currentThread().getName(), email, attempt);

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setFrom(fromEmail, fromName);
            helper.setTo(email);
            helper.setSubject("Welcome to Our Platform!");
            helper.setText(buildWelcomeEmailContent(username), true); // true = HTML

            mailSender.send(mimeMessage);

            log.info("[Thread: {}] Welcome email sent successfully to {}",
                    Thread.currentThread().getName(), email);

            saveLog(email, "SENT", null, attempt);

        } catch (MessagingException e) {
            log.error("[Thread: {}] Failed to send welcome email to {}: {}",
                    Thread.currentThread().getName(), email, e.getMessage());
            throw new RuntimeException("Email sending failed", e);
        } catch (Exception e) {
            log.error("Failed to send email to {}", email, e);
            throw new RuntimeException("Email sending failed", e);
        }
    }
     */

    @Recover
    public void recoverSendWelcomeEmail(RuntimeException e, String email, String username) {
        log.error("Giving up on welcome email to {}: {}", email, e.getMessage());
        saveLog(email, "FAILED", e.getMessage(), currentAttemptNumber());
        throw new RuntimeException("Email sending failed", e);
    }

    private void saveLog(String email, String status, String errorMessage, int attemptCount) {
        NotificationLog notificationLog = NotificationLog.builder()
                .recipientEmail(email)
                .type("WELCOME_EMAIL")
                .status(status)
                .errorMessage(errorMessage)
                .attemptCount(attemptCount)
                .createdAt(Instant.now())
                .sentAt("SENT".equals(status) ? Instant.now() : null)
                .build();

        log.info(">>> About to save NotificationLog to Mongo: {}", notificationLog);
        NotificationLog saved = notificationLogRepository.save(notificationLog);
        log.info(">>> Saved NotificationLog with id: {}", saved.getId());
    }

    private int currentAttemptNumber() {
        var context = RetrySynchronizationManager.getContext();
        // getRetryCount() bắt đầu từ 0 ở lần thử đầu tiên
        return context != null ? context.getRetryCount() + 1 : 1;
    }

    private String buildWelcomeEmailContent(String username) {
        return """
                <!DOCTYPE html>
                <html>
                <head>
                    <style>
                        body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                        .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                        .header { background-color: #4CAF50; color: white; padding: 20px; text-align: center; }
                        .content { padding: 20px; background-color: #f9f9f9; }
                        .footer { text-align: center; padding: 10px; font-size: 12px; color: #888; }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <div class="header">
                            <h1>Welcome to Our Platform!</h1>
                        </div>
                        <div class="content">
                            <h2>Hello %s!</h2>
                            <p>Thank you for registering with us. We're excited to have you on board.</p>
                            <p>You can now start exploring our services and enjoy all the features we offer.</p>
                            <p>If you have any questions, feel free to contact our support team.</p>
                            <p>Best regards,<br>The Team</p>
                        </div>
                        <div class="footer">
                            <p>&copy; 2026 NexoraBank. All rights reserved.</p>
                        </div>
                    </div>
                </body>
                </html>
                """.formatted(username);
    }
}