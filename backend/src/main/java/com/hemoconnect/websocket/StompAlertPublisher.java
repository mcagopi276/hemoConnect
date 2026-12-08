package com.hemoconnect.websocket;

import com.hemoconnect.dto.notification.NotificationDto;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class StompAlertPublisher {

    private final SimpMessagingTemplate messagingTemplate;

    public StompAlertPublisher(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void sendToUser(String userEmail, NotificationDto notification) {
        messagingTemplate.convertAndSendToUser(userEmail, "/queue/notifications", notification);
    }

    public void broadcastEmergencySummary(Map<String, Object> payload) {
        messagingTemplate.convertAndSend("/topic/emergencies", payload);
    }
}
