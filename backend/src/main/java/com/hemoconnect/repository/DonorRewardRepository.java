package com.hemoconnect.repository;

import com.hemoconnect.entity.DonorReward;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DonorRewardRepository extends JpaRepository<DonorReward, Long> {
    Optional<DonorReward> findByDonorId(Long donorId);
}
