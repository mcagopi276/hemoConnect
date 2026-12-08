package com.hemoconnect.notification;

import com.hemoconnect.dto.common.PagedResponse;
import com.hemoconnect.dto.notification.NotificationDto;
import com.hemoconnect.entity.BloodRequest;
import com.hemoconnect.entity.DonorMatch;
import com.hemoconnect.entity.Notification;
import com.hemoconnect.entity.User;
import com.hemoconnect.entity.enums.MatchStatus;
import com.hemoconnect.entity.enums.NotificationChannel;
import com.hemoconnect.entity.enums.NotificationType;
import com.hemoconnect.event.EmergencyAlertTriggeredEvent;
import com.hemoconnect.event.MatchResponseEvent;
import com.hemoconnect.exception.ResourceNotFoundException;
import com.hemoconnect.exception.UnauthorizedAccessException;
import com.hemoconnect.repository.NotificationRepository;
import com.hemoconnect.websocket.StompAlertPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final StompAlertPublisher stompAlertPublisher;
    private final EmailNotificationService emailNotificationService;

    public NotificationService(
            NotificationRepository notificationRepository,
            StompAlertPublisher stompAlertPublisher,
            EmailNotificationService emailNotificationService) {
        this.notificationRepository = notificationRepository;
        this.stompAlertPublisher = stompAlertPublisher;
        this.emailNotificationService = emailNotificationService;
    }

    @Transactional
    public NotificationDto notifyUser(
            User recipient,
            String title,
            String message,
            NotificationType type,
            NotificationChannel channel,
            String referenceType,
            Long referenceId) {

        Notification notification = new Notification();
        notification.setUser(recipient);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setNotificationType(type);
        notification.setChannel(channel);
        notification.setReferenceType(referenceType);
        notification.setReferenceId(referenceId);
        notification = notificationRepository.save(notification);

        NotificationDto dto = toDto(notification);

        if (channel == NotificationChannel.WEBSOCKET || channel == NotificationChannel.MULTI) {
            stompAlertPublisher.sendToUser(recipient.getEmail(), dto);
        }
        if (channel == NotificationChannel.EMAIL || channel == NotificationChannel.MULTI) {
            emailNotificationService.sendEmail(recipient.getEmail(), title, message);
            notification.setEmailSent(true);
            notification.setEmailSentAt(LocalDateTime.now());
            notificationRepository.save(notification);
        }

        return dto;
    }

    @EventListener
    @Transactional
    public void onEmergencyAlertTriggered(EmergencyAlertTriggeredEvent event) {
        BloodRequest req = event.getBloodRequest();
        for (DonorMatch match : event.getNewMatches()) {
            String title = String.format("%s: %s %s Needed (%s km)",
                    req.getUrgencyLevel().name(),
                    req.getBloodGroup().getLabel(),
                    req.getComponentType().name(),
                    match.getDistanceKm());
            String msg = String.format(
                    "%s (%s) requires %d unit(s) of %s %s. Your compatibility match score is %s%%. Please review and respond in HemoConnect.",
                    req.getHospital().getHospitalName(),
                    req.getHospital().getCity(),
                    req.getUnitsRequired(),
                    req.getBloodGroup().getLabel(),
                    req.getComponentType().name(),
                    match.getTotalMatchScore()
            );
            notifyUser(
                    match.getDonor().getUser(),
                    title,
                    msg,
                    NotificationType.EMERGENCY_ALERT,
                    NotificationChannel.MULTI,
                    "DONOR_MATCH",
                    match.getId()
            );
        }

        stompAlertPublisher.broadcastEmergencySummary(Map.of(
                "requestId", req.getId(),
                "requestCode", req.getRequestCode(),
                "hospitalName", req.getHospital().getHospitalName(),
                "city", req.getHospital().getCity(),
                "bloodGroup", req.getBloodGroup().name(),
                "componentType", req.getComponentType().name(),
                "urgencyLevel", req.getUrgencyLevel().name(),
                "radiusKm", event.getRadiusKm(),
                "escalationTier", event.getEscalationTier()
        ));
    }

    @EventListener
    @Transactional
    public void onMatchResponse(MatchResponseEvent event) {
        DonorMatch match = event.getMatch();
        BloodRequest req = match.getRequest();
        boolean accepted = match.getMatchStatus() == MatchStatus.ACCEPTED;

        String title = accepted
                ? "Donor Accepted Request " + req.getRequestCode()
                : "Donor Declined Request " + req.getRequestCode();
        String msg = accepted
                ? String.format("Donor %s (%s) accepted request %s. Contact details are now disclosed in the request tracking view.",
                match.getDonor().getDonorCode(), match.getDonor().getBloodGroup().getLabel(), req.getRequestCode())
                : String.format("Donor %s declined request %s.", match.getDonor().getDonorCode(), req.getRequestCode());

        notifyUser(
                req.getRequestedByUser(),
                title,
                msg,
                NotificationType.MATCH_RESPONSE,
                NotificationChannel.MULTI,
                "BLOOD_REQUEST",
                req.getId()
        );
    }

    @Transactional(readOnly = true)
    public PagedResponse<NotificationDto> getMyNotifications(Long userId, Pageable pageable) {
        Page<Notification> page = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        return PagedResponse.from(page.map(this::toDto));
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    @Transactional
    public NotificationDto markAsRead(Long userId, Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        if (!notification.getUser().getId().equals(userId)) {
            throw new UnauthorizedAccessException("Cannot access another user's notification");
        }
        notification.setRead(true);
        notification.setReadAt(LocalDateTime.now());
        return toDto(notificationRepository.save(notification));
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        Page<Notification> page = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, Pageable.unpaged());
        LocalDateTime now = LocalDateTime.now();
        page.getContent().stream()
                .filter(n -> !n.isRead())
                .forEach(n -> {
                    n.setRead(true);
                    n.setReadAt(now);
                    notificationRepository.save(n);
                });
    }

    private NotificationDto toDto(Notification entity) {
        NotificationDto dto = new NotificationDto();
        dto.setId(entity.getId());
        dto.setTitle(entity.getTitle());
        dto.setMessage(entity.getMessage());
        dto.setNotificationType(entity.getNotificationType());
        dto.setChannel(entity.getChannel());
        dto.setReferenceType(entity.getReferenceType());
        dto.setReferenceId(entity.getReferenceId());
        dto.setRead(entity.isRead());
        dto.setEmailSent(entity.isEmailSent());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }
}
