package com.hemoconnect.repository;

import com.hemoconnect.entity.BloodRequest;
import com.hemoconnect.entity.enums.RequestStatus;
import com.hemoconnect.entity.enums.UrgencyLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface BloodRequestRepository extends JpaRepository<BloodRequest, Long> {
    Optional<BloodRequest> findByRequestCode(String requestCode);
    Page<BloodRequest> findByHospitalId(Long hospitalId, Pageable pageable);
    Page<BloodRequest> findByStatusIn(Collection<RequestStatus> statuses, Pageable pageable);
    List<BloodRequest> findByStatusInAndResponseDeadlineBefore(Collection<RequestStatus> statuses, LocalDateTime cutoff);
    long countByStatusIn(Collection<RequestStatus> statuses);
    long countByUrgencyLevelAndStatusIn(UrgencyLevel urgency, Collection<RequestStatus> statuses);
}
