package com.hemoconnect.repository;

import com.hemoconnect.entity.LoginHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;

public interface LoginHistoryRepository extends JpaRepository<LoginHistory, Long> {
    Page<LoginHistory> findByOrderByCreatedAtDesc(Pageable pageable);
    Page<LoginHistory> findBySuspiciousFlagTrueOrderByCreatedAtDesc(Pageable pageable);
    Page<LoginHistory> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    long countByAttemptedEmailIgnoreCaseAndLoginStatusNotAndCreatedAtAfter(
            String attemptedEmail, com.hemoconnect.entity.enums.LoginStatus status, Instant since);
}
