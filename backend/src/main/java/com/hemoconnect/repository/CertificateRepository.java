package com.hemoconnect.repository;

import com.hemoconnect.entity.Certificate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CertificateRepository extends JpaRepository<Certificate, Long> {
    Optional<Certificate> findByCertificateNumber(String certificateNumber);
    Optional<Certificate> findByVerificationHash(String verificationHash);
    Optional<Certificate> findByDonationId(Long donationId);
    Page<Certificate> findByDonorIdOrderByIssuedAtDesc(Long donorId, Pageable pageable);
}
