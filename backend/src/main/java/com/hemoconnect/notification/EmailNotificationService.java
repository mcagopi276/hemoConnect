package com.hemoconnect.notification;

import com.hemoconnect.config.AppProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailNotificationService {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationService.class);

    private final JavaMailSender mailSender;
    private final AppProperties appProperties;

    public EmailNotificationService(JavaMailSender mailSender, AppProperties appProperties) {
        this.mailSender = mailSender;
        this.appProperties = appProperties;
    }

    @Async
    public void sendEmail(String to, String subject, String body) {
        if (!appProperties.getMail().isEnabled()) {
            log.info("[MAIL-DISABLED-DEV] To: {} | Subject: {} | Body: {}", to, subject, body);
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(appProperties.getMail().getFrom());
            message.setTo(to);
            message.setSubject("[HemoConnect] " + subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Dispatched email notification to {}", to);
        } catch (Exception ex) {
            log.error("Failed to send email notification to {}: {}", to, ex.getMessage());
        }
    }
}
