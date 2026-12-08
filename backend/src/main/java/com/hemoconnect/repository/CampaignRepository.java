package com.hemoconnect.repository;

import com.hemoconnect.entity.Campaign;
import com.hemoconnect.entity.enums.CampaignStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CampaignRepository extends JpaRepository<Campaign, Long> {
    Optional<Campaign> findByCampaignCode(String campaignCode);
    Page<Campaign> findByStatus(CampaignStatus status, Pageable pageable);
    Page<Campaign> findByOrganizerHospitalId(Long hospitalId, Pageable pageable);
    Page<Campaign> findByCityIgnoreCase(String city, Pageable pageable);
}
