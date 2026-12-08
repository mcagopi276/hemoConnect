package com.hemoconnect.matching;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hemoconnect.dto.request.DonorMatchDto;
import com.hemoconnect.entity.BloodCompatibility;
import com.hemoconnect.entity.BloodRequest;
import com.hemoconnect.entity.DonorMatch;
import com.hemoconnect.entity.DonorProfile;
import com.hemoconnect.entity.enums.*;
import com.hemoconnect.repository.DonorMatchRepository;
import com.hemoconnect.repository.DonorProfileRepository;
import com.hemoconnect.util.GeoMaskingUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * Deterministic, explainable donor recommendation engine.
 * Hard medical/prototype eligibility checks (compatibility, deferral status,
 * configurable gap days, availability, radius) are NEVER overridden by ranking scores.
 */
@Service
public class DonorMatchingService {

    private static final Logger log = LoggerFactory.getLogger(DonorMatchingService.class);

    private static final double WEIGHT_COMPATIBILITY = 0.40;
    private static final double WEIGHT_DISTANCE = 0.30;
    private static final double WEIGHT_AVAILABILITY = 0.20;
    private static final double WEIGHT_RELIABILITY = 0.10;

    private final ComponentCompatibilityService compatibilityService;
    private final DonorProfileRepository donorProfileRepository;
    private final DonorMatchRepository donorMatchRepository;
    private final ObjectMapper objectMapper;

    public DonorMatchingService(
            ComponentCompatibilityService compatibilityService,
            DonorProfileRepository donorProfileRepository,
            DonorMatchRepository donorMatchRepository,
            ObjectMapper objectMapper) {
        this.compatibilityService = compatibilityService;
        this.donorProfileRepository = donorProfileRepository;
        this.donorMatchRepository = donorMatchRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public List<DonorMatch> generateMatchesForRequest(BloodRequest request) {
        Map<BloodGroup, BloodCompatibility> ruleMap = compatibilityService.getValidatedRulesForRecipient(
                request.getComponentType(), request.getBloodGroup());

        List<DonorProfile> candidates = donorProfileRepository.findEligibleCandidatesByBloodGroups(
                ruleMap.keySet(),
                List.of(ScreeningStatus.PROTOTYPE_ELIGIBLE, ScreeningStatus.PENDING_CLINICAL_SCREENING)
        );

        boolean requiresEmergencyOptIn = request.getUrgencyLevel() != UrgencyLevel.NORMAL;
        LocalDate today = LocalDate.now();
        int radiusKm = request.getSearchRadiusKm();

        List<DonorMatch> newlyCreated = new ArrayList<>();

        for (DonorProfile donor : candidates) {
            if (requiresEmergencyOptIn && !donor.isEmergencyOptIn()) {
                continue;
            }
            if (!passesPrototypeGapFilter(donor, today)) {
                continue;
            }
            if (donorMatchRepository.findByRequestIdAndDonorId(request.getId(), donor.getId()).isPresent()) {
                continue;
            }

            double distanceKm = GeoMaskingUtil.calculateHaversineKm(
                    request.getHospital().getLatitude(),
                    request.getHospital().getLongitude(),
                    donor.getLatitude(),
                    donor.getLongitude()
            );

            if (distanceKm > radiusKm) {
                continue;
            }

            BloodCompatibility rule = ruleMap.get(donor.getBloodGroup());
            double compatScore = computeCompatibilityScore(rule.getCompatibilityLevel());
            double distanceScore = Math.max(0.0, 100.0 * (1.0 - (distanceKm / (radiusKm + 1.0))));
            double availabilityScore = donor.getScreeningStatus() == ScreeningStatus.PROTOTYPE_ELIGIBLE ? 100.0 : 80.0;
            double reliabilityScore = Math.min(100.0, 70.0 + (donor.getTotalDonations() * 5.0));

            double totalScore = (compatScore * WEIGHT_COMPATIBILITY)
                    + (distanceScore * WEIGHT_DISTANCE)
                    + (availabilityScore * WEIGHT_AVAILABILITY)
                    + (reliabilityScore * WEIGHT_RELIABILITY);

            DonorMatch match = new DonorMatch();
            match.setRequest(request);
            match.setDonor(donor);
            match.setCompatibilityRule(rule);
            match.setDistanceKm(bd(distanceKm));
            match.setCompatibilityScore(bd(compatScore));
            match.setDistanceScore(bd(distanceScore));
            match.setAvailabilityScore(bd(availabilityScore));
            match.setReliabilityScore(bd(reliabilityScore));
            match.setTotalMatchScore(bd(totalScore));
            match.setMatchStatus(MatchStatus.NOTIFIED);
            match.setContactDisclosed(false);
            match.setNotifiedAt(LocalDateTime.now());
            match.setExplanationJson(buildExplanationJson(request, donor, rule, distanceKm, today, totalScore));

            newlyCreated.add(donorMatchRepository.save(match));
        }

        newlyCreated.sort(Comparator.comparing(DonorMatch::getTotalMatchScore).reversed());
        return newlyCreated;
    }

    public boolean passesPrototypeGapFilter(DonorProfile donor, LocalDate today) {
        if (donor.getDeferralUntilDate() != null && donor.getDeferralUntilDate().isAfter(today)) {
            return false;
        }
        if (donor.getLastDonationDate() == null) {
            return true;
        }
        LocalDate nextEligible = donor.getLastDonationDate().plusDays(donor.getConfiguredGapDays());
        return !nextEligible.isAfter(today);
    }

    public DonorMatchDto toDto(DonorMatch match, boolean includeDisclosedContact) {
        DonorMatchDto dto = new DonorMatchDto();
        dto.setId(match.getId());
        dto.setRequestId(match.getRequest().getId());
        dto.setRequestCode(match.getRequest().getRequestCode());
        dto.setHospitalName(match.getRequest().getHospital().getHospitalName());
        dto.setHospitalCity(match.getRequest().getHospital().getCity());
        dto.setComponentType(match.getRequest().getComponentType());
        dto.setRequestedBloodGroup(match.getRequest().getBloodGroup());
        dto.setUrgencyLevel(match.getRequest().getUrgencyLevel());

        DonorProfile donor = match.getDonor();
        dto.setDonorId(donor.getId());
        dto.setDonorCode(donor.getDonorCode());
        dto.setDonorBloodGroup(donor.getBloodGroup());
        dto.setDonorCity(donor.getCity());
        dto.setApproxLatitude(donor.getApproxLatitude());
        dto.setApproxLongitude(donor.getApproxLongitude());
        dto.setDistanceKm(match.getDistanceKm());
        dto.setCompatibilityScore(match.getCompatibilityScore());
        dto.setAvailabilityScore(match.getAvailabilityScore());
        dto.setDistanceScore(match.getDistanceScore());
        dto.setReliabilityScore(match.getReliabilityScore());
        dto.setTotalMatchScore(match.getTotalMatchScore());
        dto.setExplanationJson(match.getExplanationJson());
        dto.setMatchStatus(match.getMatchStatus());
        dto.setContactDisclosed(match.isContactDisclosed());
        dto.setDonorResponseNote(match.getDonorResponseNote());
        dto.setNotifiedAt(match.getNotifiedAt());
        dto.setRespondedAt(match.getRespondedAt());

        if (includeDisclosedContact && match.isContactDisclosed()) {
            dto.setDisclosedDonorName(donor.getUser().getFullName());
            dto.setDisclosedDonorPhone(donor.getUser().getPhone());
        }
        return dto;
    }

    private double computeCompatibilityScore(CompatibilityLevel level) {
        return switch (level) {
            case EXACT_MATCH -> 100.0;
            case COMPATIBLE -> 85.0;
            case EMERGENCY_ALTERNATIVE -> 65.0;
        };
    }

    private String buildExplanationJson(
            BloodRequest request,
            DonorProfile donor,
            BloodCompatibility rule,
            double distanceKm,
            LocalDate today,
            double totalScore) {
        Map<String, Object> explanation = new LinkedHashMap<>();
        explanation.put("component", request.getComponentType().name());
        explanation.put("recipientGroup", request.getBloodGroup().name());
        explanation.put("donorGroup", donor.getBloodGroup().name());
        explanation.put("compatibilityLevel", rule.getCompatibilityLevel().name());
        explanation.put("requiresMedicalReview", rule.isRequiresMedicalReview());
        explanation.put("guidelineReference", rule.getGuidelineReference());
        explanation.put("distanceKm", distanceKm);
        explanation.put("searchRadiusKm", request.getSearchRadiusKm());
        explanation.put("gapDaysConfigured", donor.getConfiguredGapDays());
        explanation.put("daysSinceLastDonation", donor.getLastDonationDate() != null
                ? ChronoUnit.DAYS.between(donor.getLastDonationDate(), today)
                : null);
        explanation.put("totalMatchScore", bd(totalScore));
        explanation.put("weights", Map.of(
                "compatibility", WEIGHT_COMPATIBILITY,
                "distance", WEIGHT_DISTANCE,
                "availability", WEIGHT_AVAILABILITY,
                "reliability", WEIGHT_RELIABILITY
        ));
        explanation.put("disclaimer",
                "Prototype pre-screening match only; final donor eligibility and crossmatch must be cleared by qualified blood-bank medical personnel.");
        try {
            return objectMapper.writeValueAsString(explanation);
        } catch (JsonProcessingException ex) {
            log.warn("Failed to serialize match explanation JSON: {}", ex.getMessage());
            return "{}";
        }
    }

    private BigDecimal bd(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }
}
