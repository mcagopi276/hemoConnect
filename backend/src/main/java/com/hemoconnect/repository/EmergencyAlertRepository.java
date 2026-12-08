package com.hemoconnect.repository;

import com.hemoconnect.entity.EmergencyAlert;
import com.hemoconnect.entity.enums.AlertStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmergencyAlertRepository extends JpaRepository<EmergencyAlert, Long> {
    List<EmergencyAlert> findByRequestIdOrderByTriggeredAtDesc(Long requestId);
    List<EmergencyAlert> findByStatusOrderByTriggeredAtDesc(AlertStatus status);
}
