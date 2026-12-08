package com.hemoconnect.repository;

import com.hemoconnect.entity.DonorMatch;
import com.hemoconnect.entity.enums.MatchStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DonorMatchRepository extends JpaRepository<DonorMatch, Long> {
    List<DonorMatch> findByRequestIdOrderByTotalMatchScoreDesc(Long requestId);
    Page<DonorMatch> findByDonorId(Long donorId, Pageable pageable);
    Optional<DonorMatch> findByRequestIdAndDonorId(Long requestId, Long donorId);
    long countByRequestIdAndMatchStatus(Long requestId, MatchStatus status);
}
