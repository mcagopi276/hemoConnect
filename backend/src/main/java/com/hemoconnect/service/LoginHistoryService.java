package com.hemoconnect.service;

import com.hemoconnect.dto.auth.LoginHistoryDto;
import com.hemoconnect.dto.common.PagedResponse;
import com.hemoconnect.entity.LoginHistory;
import com.hemoconnect.entity.User;
import com.hemoconnect.entity.enums.AuditSeverity;
import com.hemoconnect.entity.enums.LoginStatus;
import com.hemoconnect.repository.LoginHistoryRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;

@Service
public class LoginHistoryService {

    private final LoginHistoryRepository loginHistoryRepository;
    private final AuditLogService auditLogService;

    public LoginHistoryService(LoginHistoryRepository loginHistoryRepository, AuditLogService auditLogService) {
        this.loginHistoryRepository = loginHistoryRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public void recordAttempt(User user, String attemptedEmail, LoginStatus status, HttpServletRequest request) {
        LoginHistory history = new LoginHistory();
        history.setUser(user);
        history.setAttemptedEmail(attemptedEmail.toLowerCase());
        history.setLoginStatus(status);
        history.setIpAddress(extractIp(request));
        history.setUserAgent(extractUserAgent(request));

        if (status != LoginStatus.SUCCESS) {
            Instant windowStart = Instant.now().minus(15, ChronoUnit.MINUTES);
            long recentFailures = loginHistoryRepository.countByAttemptedEmailIgnoreCaseAndLoginStatusNotAndCreatedAtAfter(
                    attemptedEmail, LoginStatus.SUCCESS, windowStart);
            if (recentFailures >= 2) {
                history.setSuspiciousFlag(true);
                history.setSuspiciousReason("Repeated failed login attempts within 15 minutes");
                auditLogService.logEvent(
                        user,
                        "SUSPICIOUS_LOGIN_ACTIVITY",
                        "LOGIN_HISTORY",
                        null,
                        Map.of("email", attemptedEmail, "recentFailures", recentFailures + 1, "status", status.name()),
                        AuditSeverity.SECURITY_ALERT,
                        request
                );
            }
        }
        loginHistoryRepository.save(history);
    }

    @Transactional(readOnly = true)
    public PagedResponse<LoginHistoryDto> getLoginHistory(boolean suspiciousOnly, Pageable pageable) {
        Page<LoginHistory> page = suspiciousOnly
                ? loginHistoryRepository.findBySuspiciousFlagTrueOrderByCreatedAtDesc(pageable)
                : loginHistoryRepository.findByOrderByCreatedAtDesc(pageable);
        return PagedResponse.from(page.map(this::toDto));
    }

    @Transactional(readOnly = true)
    public PagedResponse<LoginHistoryDto> getUserLoginHistory(Long userId, Pageable pageable) {
        return PagedResponse.from(loginHistoryRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable).map(this::toDto));
    }

    private LoginHistoryDto toDto(LoginHistory entity) {
        LoginHistoryDto dto = new LoginHistoryDto();
        dto.setId(entity.getId());
        dto.setUserId(entity.getUser() != null ? entity.getUser().getId() : null);
        dto.setAttemptedEmail(entity.getAttemptedEmail());
        dto.setLoginStatus(entity.getLoginStatus());
        dto.setIpAddress(entity.getIpAddress());
        dto.setUserAgent(entity.getUserAgent());
        dto.setSuspiciousFlag(entity.isSuspiciousFlag());
        dto.setSuspiciousReason(entity.getSuspiciousReason());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }

    private String extractIp(HttpServletRequest request) {
        if (request == null) return "SYSTEM";
        String forwarded = request.getHeader("X-Forwarded-For");
        return (forwarded != null && !forwarded.isBlank()) ? forwarded.split(",")[0].trim() : request.getRemoteAddr();
    }

    private String extractUserAgent(HttpServletRequest request) {
        if (request == null) return null;
        String ua = request.getHeader("User-Agent");
        return (ua != null && ua.length() > 255) ? ua.substring(0, 255) : ua;
    }
}
