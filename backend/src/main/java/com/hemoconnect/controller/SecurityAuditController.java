package com.hemoconnect.controller;

import com.hemoconnect.dto.auth.AuditLogDto;
import com.hemoconnect.dto.auth.LoginHistoryDto;
import com.hemoconnect.dto.common.PagedResponse;
import com.hemoconnect.entity.enums.AuditSeverity;
import com.hemoconnect.security.CustomUserPrincipal;
import com.hemoconnect.service.AuditLogService;
import com.hemoconnect.service.LoginHistoryService;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class SecurityAuditController {

    private final AuditLogService auditLogService;
    private final LoginHistoryService loginHistoryService;

    public SecurityAuditController(AuditLogService auditLogService, LoginHistoryService loginHistoryService) {
        this.auditLogService = auditLogService;
        this.loginHistoryService = loginHistoryService;
    }

    @GetMapping("/admin/audit-logs")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PagedResponse<AuditLogDto>> getAuditLogs(
            @RequestParam(required = false) AuditSeverity severity,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(auditLogService.getAuditLogs(severity, PageRequest.of(page, Math.min(size, 100))));
    }

    @GetMapping("/admin/login-history")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PagedResponse<LoginHistoryDto>> getLoginHistory(
            @RequestParam(defaultValue = "false") boolean suspiciousOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(loginHistoryService.getLoginHistory(suspiciousOnly, PageRequest.of(page, Math.min(size, 100))));
    }

    @GetMapping("/auth/login-history/me")
    public ResponseEntity<PagedResponse<LoginHistoryDto>> getMyLoginHistory(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(loginHistoryService.getUserLoginHistory(principal.getId(), PageRequest.of(page, Math.min(size, 50))));
    }
}
