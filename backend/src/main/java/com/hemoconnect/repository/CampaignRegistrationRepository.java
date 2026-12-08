package com.hemoconnect.repository;

import com.hemoconnect.entity.CampaignRegistration;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CampaignRegistrationRepository extends JpaRepository<CampaignRegistration, Long> {
    boolean existsByCampaignIdAndDonorId(Long campaignId, Long donorId);
    Optional<CampaignRegistration> findByCampaignIdAndDonorId(Long campaignId, Long donorId);
    List<CampaignRegistration> findByCampaignId(Long campaignId);
    List<CampaignRegistration> findByDonorId(Long donorId);
}
