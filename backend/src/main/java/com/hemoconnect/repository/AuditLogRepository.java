package com.hemoconnect.repository;

import com.hemoconnect.entity.AuditLog;
import com.hemoconnect.entity.enums.AuditSeverity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    Page<AuditLog> findByOrderByCreatedAtDesc(Pageable pageable);
    Page<AuditLog> findBySeverityOrderByCreatedAtDesc(AuditSeverity severity, Pageable pageable);
    Page<AuditLog> findByActorUserIdOrderByCreatedAtDesc(Long actorUserId, Pageable pageable);
}
