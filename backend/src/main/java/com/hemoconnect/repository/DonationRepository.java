package com.hemoconnect.repository;

import com.hemoconnect.entity.Donation;
import com.hemoconnect.entity.enums.DonationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DonationRepository extends JpaRepository<Donation, Long> {
    Optional<Donation> findByDonationCode(String donationCode);
    Page<Donation> findByDonorIdOrderByDonationDateDesc(Long donorId, Pageable pageable);
    Page<Donation> findByHospitalIdOrderByDonationDateDesc(Long hospitalId, Pageable pageable);
    long countByStatus(DonationStatus status);
}
