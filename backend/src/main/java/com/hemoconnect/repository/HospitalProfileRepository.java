package com.hemoconnect.repository;

import com.hemoconnect.entity.HospitalProfile;
import com.hemoconnect.entity.enums.VerificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HospitalProfileRepository extends JpaRepository<HospitalProfile, Long> {
    Optional<HospitalProfile> findByUserId(Long userId);
    Optional<HospitalProfile> findByHospitalCode(String hospitalCode);
    boolean existsByRegistrationNumber(String registrationNumber);
    Page<HospitalProfile> findByVerificationStatus(VerificationStatus status, Pageable pageable);
    List<HospitalProfile> findByVerificationStatus(VerificationStatus status);
    long countByVerificationStatus(VerificationStatus status);
}
