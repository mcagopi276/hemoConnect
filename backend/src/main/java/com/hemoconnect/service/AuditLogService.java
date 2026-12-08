package com.hemoconnect.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hemoconnect.dto.auth.AuditLogDto;
import com.hemoconnect.dto.common.PagedResponse;
import com.hemoconnect.entity.AuditLog;
import com.hemoconnect.entity.User;
import com.hemoconnect.entity.enums.AuditSeverity;
import com.hemoconnect.repository.AuditLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class AuditLogService {

    private static final Logger log = LoggerFactory.getLogger(AuditLogService.class);

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    public AuditLogService(AuditLogRepository auditLogRepository, ObjectMapper objectMapper) {
        this.auditLogRepository = auditLogRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void logEvent(
            User actor,
            String action,
            String entityType,
            Long entityId,
            Map<String, Object> details,
            AuditSeverity severity,
            HttpServletRequest request) {
        AuditLog entry = new AuditLog();
        entry.setActorUser(actor);
        entry.setActorRole(actor != null ? actor.getRole().name() : "ANONYMOUS");
        entry.setAction(action);
        entry.setEntityType(entityType);
        entry.setEntityId(entityId);
        entry.setSeverity(severity != null ? severity : AuditSeverity.INFO);
        entry.setIpAddress(extractIp(request));
        entry.setUserAgent(extractUserAgent(request));
        if (details != null && !details.isEmpty()) {
            try {
                entry.setDetailsJson(objectMapper.writeValueAsString(details));
            } catch (JsonProcessingException ex) {
                log.warn("Failed to serialize audit log details: {}", ex.getMessage());
            }
        }
        auditLogRepository.save(entry);
    }

    @Transactional(readOnly = true)
    public PagedResponse<AuditLogDto> getAuditLogs(AuditSeverity severity, Pageable pageable) {
        Page<AuditLog> page = (severity != null)
                ? auditLogRepository.findBySeverityOrderByCreatedAtDesc(severity, pageable)
                : auditLogRepository.findByOrderByCreatedAtDesc(pageable);
        return PagedResponse.from(page.map(this::toDto));
    }

    private AuditLogDto toDto(AuditLog entity) {
        AuditLogDto dto = new AuditLogDto();
        dto.setId(entity.getId());
        if (entity.getActorUser() != null) {
            dto.setActorUserId(entity.getActorUser().getId());
            dto.setActorEmail(entity.getActorUser().getEmail());
        }
        dto.setActorRole(entity.getActorRole());
        dto.setAction(entity.getAction());
        dto.setEntityType(entity.getEntityType());
        dto.setEntityId(entity.getEntityId());
        dto.setDetailsJson(entity.getDetailsJson());
        dto.setIpAddress(entity.getIpAddress());
        dto.setSeverity(entity.getSeverity());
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
