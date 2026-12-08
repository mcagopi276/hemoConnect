package com.hemoconnect.matching;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hemoconnect.entity.*;
import com.hemoconnect.entity.enums.*;
import com.hemoconnect.repository.DonorMatchRepository;
import com.hemoconnect.repository.DonorProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DonorMatchingServiceTest {

    @Mock private ComponentCompatibilityService compatibilityService;
    @Mock private DonorProfileRepository donorProfileRepository;
    @Mock private DonorMatchRepository donorMatchRepository;

    private DonorMatchingService matchingService;

    @BeforeEach
    void setUp() {
        matchingService = new DonorMatchingService(
                compatibilityService, donorProfileRepository, donorMatchRepository, new ObjectMapper());
    }

    @Test
    void generateMatches_shouldExcludeDonorsWithin90DayGapAndRankEligibleDonors() {
        HospitalProfile hospital = new HospitalProfile();
        hospital.setId(1L);
        hospital.setHospitalName("Test Hospital");
        hospital.setLatitude(new BigDecimal("18.516726"));
        hospital.setLongitude(new BigDecimal("73.841520"));

        BloodRequest request = new BloodRequest();
        request.setId(10L);
        request.setRequestCode("HC-REQ-2026-TEST");
        request.setHospital(hospital);
        request.setBloodGroup(BloodGroup.O_NEG);
        request.setComponentType(ComponentType.PRBC);
        request.setUrgencyLevel(UrgencyLevel.CRITICAL);
        request.setSearchRadiusKm(10);

        BloodCompatibility rule = new BloodCompatibility();
        rule.setId(1L);
        rule.setComponentType(ComponentType.PRBC);
        rule.setDonorBloodGroup(BloodGroup.O_NEG);
        rule.setRecipientBloodGroup(BloodGroup.O_NEG);
        rule.setCompatibilityLevel(CompatibilityLevel.EXACT_MATCH);
        rule.setGuidelineReference("NBTC Test");

        DonorProfile eligibleDonor = buildDonor(101L, "HC-DNR-1", BloodGroup.O_NEG,
                new BigDecimal("18.507350"), new BigDecimal("73.807650"), LocalDate.now().minusDays(120));
        DonorProfile recentDonor = buildDonor(102L, "HC-DNR-2", BloodGroup.O_NEG,
                new BigDecimal("18.517000"), new BigDecimal("73.842000"), LocalDate.now().minusDays(20));
        DonorProfile farDonor = buildDonor(103L, "HC-DNR-3", BloodGroup.O_NEG,
                new BigDecimal("19.076000"), new BigDecimal("72.877700"), LocalDate.now().minusDays(150));

        when(compatibilityService.getValidatedRulesForRecipient(ComponentType.PRBC, BloodGroup.O_NEG))
                .thenReturn(Map.of(BloodGroup.O_NEG, rule));
        when(donorProfileRepository.findEligibleCandidatesByBloodGroups(anyCollection(), anyCollection()))
                .thenReturn(List.of(eligibleDonor, recentDonor, farDonor));
        when(donorMatchRepository.findByRequestIdAndDonorId(any(), any())).thenReturn(Optional.empty());
        when(donorMatchRepository.save(any(DonorMatch.class))).thenAnswer(inv -> inv.getArgument(0));

        List<DonorMatch> matches = matchingService.generateMatchesForRequest(request);

        assertThat(matches).hasSize(1);
        DonorMatch match = matches.get(0);
        assertThat(match.getDonor().getDonorCode()).isEqualTo("HC-DNR-1");
        assertThat(match.isContactDisclosed()).isFalse();
        assertThat(match.getExplanationJson()).contains("EXACT_MATCH").contains("disclaimer");
    }

    private DonorProfile buildDonor(Long id, String code, BloodGroup bg, BigDecimal lat, BigDecimal lng, LocalDate lastDonation) {
        User u = new User();
        u.setId(id);
        u.setFullName("Donor " + code);
        u.setPhone("+919800000000");

        DonorProfile d = new DonorProfile();
        d.setId(id);
        d.setUser(u);
        d.setDonorCode(code);
        d.setBloodGroup(bg);
        d.setLatitude(lat);
        d.setLongitude(lng);
        d.setApproxLatitude(lat);
        d.setApproxLongitude(lng);
        d.setAvailable(true);
        d.setEmergencyOptIn(true);
        d.setConfiguredGapDays(90);
        d.setLastDonationDate(lastDonation);
        d.setScreeningStatus(ScreeningStatus.PROTOTYPE_ELIGIBLE);
        d.setTotalDonations(3);
        return d;
    }
}
