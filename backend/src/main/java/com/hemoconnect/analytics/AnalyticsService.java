package com.hemoconnect.analytics;

import com.hemoconnect.entity.enums.*;
import com.hemoconnect.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
public class AnalyticsService {

    private static final List<RequestStatus> ACTIVE_REQ_STATUSES = List.of(
            RequestStatus.OPEN, RequestStatus.MATCHING, RequestStatus.IN_PROGRESS, RequestStatus.PARTIALLY_FULFILLED);

    private final UserRepository userRepository;
    private final DonorProfileRepository donorProfileRepository;
    private final HospitalProfileRepository hospitalProfileRepository;
    private final BloodRequestRepository bloodRequestRepository;
    private final DonationRepository donationRepository;
    private final BloodInventoryRepository bloodInventoryRepository;

    public AnalyticsService(
            UserRepository userRepository,
            DonorProfileRepository donorProfileRepository,
            HospitalProfileRepository hospitalProfileRepository,
            BloodRequestRepository bloodRequestRepository,
            DonationRepository donationRepository,
            BloodInventoryRepository bloodInventoryRepository) {
        this.userRepository = userRepository;
        this.donorProfileRepository = donorProfileRepository;
        this.hospitalProfileRepository = hospitalProfileRepository;
        this.bloodRequestRepository = bloodRequestRepository;
        this.donationRepository = donationRepository;
        this.bloodInventoryRepository = bloodInventoryRepository;
    }

    @Transactional(readOnly = true)
    public AnalyticsOverviewDto getOverview() {
        AnalyticsOverviewDto dto = new AnalyticsOverviewDto();
        dto.setTotalUsers(userRepository.count());
        dto.setTotalDonors(donorProfileRepository.count());
        dto.setAvailableDonors(donorProfileRepository.countByAvailableTrue());
        dto.setVerifiedHospitals(hospitalProfileRepository.countByVerificationStatus(VerificationStatus.VERIFIED));
        dto.setPendingHospitals(hospitalProfileRepository.countByVerificationStatus(VerificationStatus.PENDING));
        dto.setActiveRequests(bloodRequestRepository.countByStatusIn(ACTIVE_REQ_STATUSES));
        dto.setCriticalRequests(bloodRequestRepository.countByUrgencyLevelAndStatusIn(UrgencyLevel.CRITICAL, ACTIVE_REQ_STATUSES));
        dto.setTotalClearedDonations(donationRepository.countByStatus(DonationStatus.CLEARED));
        dto.setExpiringSoonBatches(bloodInventoryRepository.findByStatusAndExpiryDateLessThanEqual(
                InventoryStatus.AVAILABLE, LocalDate.now().plusDays(3)).size());

        List<Object[]> rows = bloodInventoryRepository.summarizeAvailableStockNetworkWide();
        Map<BloodGroup, Long> byGroup = new EnumMap<>(BloodGroup.class);
        Map<ComponentType, Long> byComponent = new EnumMap<>(ComponentType.class);
        long totalUnits = 0;

        for (Object[] row : rows) {
            BloodGroup bg = (BloodGroup) row[0];
            ComponentType ct = (ComponentType) row[1];
            long units = ((Number) row[2]).longValue();
            byGroup.merge(bg, units, Long::sum);
            byComponent.merge(ct, units, Long::sum);
            totalUnits += units;
        }
        dto.setTotalAvailableUnits(totalUnits);

        List<Map<String, Object>> groupList = new ArrayList<>();
        for (BloodGroup bg : BloodGroup.values()) {
            groupList.add(Map.of("bloodGroup", bg.getLabel(), "units", byGroup.getOrDefault(bg, 0L)));
        }
        dto.setStockByBloodGroup(groupList);

        List<Map<String, Object>> compList = new ArrayList<>();
        for (ComponentType ct : ComponentType.values()) {
            compList.add(Map.of("componentType", ct.name(), "units", byComponent.getOrDefault(ct, 0L)));
        }
        dto.setStockByComponent(compList);

        return dto;
    }
}
