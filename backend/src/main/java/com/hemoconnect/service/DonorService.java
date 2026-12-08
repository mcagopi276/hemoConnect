package com.hemoconnect.service;

import com.hemoconnect.dto.common.PagedResponse;
import com.hemoconnect.dto.donor.*;
import com.hemoconnect.entity.BloodCompatibility;
import com.hemoconnect.entity.DonorProfile;
import com.hemoconnect.entity.HospitalProfile;
import com.hemoconnect.entity.enums.*;
import com.hemoconnect.exception.ResourceNotFoundException;
import com.hemoconnect.exception.UnauthorizedAccessException;
import com.hemoconnect.mapper.DonorMapper;
import com.hemoconnect.repository.BloodCompatibilityRepository;
import com.hemoconnect.repository.DonorProfileRepository;
import com.hemoconnect.repository.HospitalProfileRepository;
import com.hemoconnect.security.CustomUserPrincipal;
import com.hemoconnect.util.GeoMaskingUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DonorService {

    private final DonorProfileRepository donorProfileRepository;
    private final HospitalProfileRepository hospitalProfileRepository;
    private final BloodCompatibilityRepository bloodCompatibilityRepository;
    private final DonorMapper donorMapper;
    private final QrCodeService qrCodeService;

    public DonorService(
            DonorProfileRepository donorProfileRepository,
            HospitalProfileRepository hospitalProfileRepository,
            BloodCompatibilityRepository bloodCompatibilityRepository,
            DonorMapper donorMapper,
            QrCodeService qrCodeService) {
        this.donorProfileRepository = donorProfileRepository;
        this.hospitalProfileRepository = hospitalProfileRepository;
        this.bloodCompatibilityRepository = bloodCompatibilityRepository;
        this.donorMapper = donorMapper;
        this.qrCodeService = qrCodeService;
    }

    @Transactional(readOnly = true)
    public DonorProfileDto getMyProfile(Long userId) {
        DonorProfile profile = donorProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Donor profile not found"));
        return donorMapper.toPrivateDto(profile);
    }

    @Transactional
    public DonorProfileDto updateMyProfile(Long userId, DonorProfileUpdateRequest req) {
        DonorProfile profile = donorProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Donor profile not found"));

        profile.getUser().setFullName(req.getFullName().trim());
        profile.setWeightKg(req.getWeightKg());
        profile.setAddressLine(req.getAddressLine());
        profile.setCity(req.getCity().trim());
        profile.setState(req.getState().trim());
        profile.setPostalCode(req.getPostalCode().trim());
        profile.setLatitude(req.getLatitude());
        profile.setLongitude(req.getLongitude());
        profile.setApproxLatitude(GeoMaskingUtil.maskCoordinate(req.getLatitude()));
        profile.setApproxLongitude(GeoMaskingUtil.maskCoordinate(req.getLongitude()));
        profile.setAvailable(req.isAvailable());
        profile.setEmergencyOptIn(req.isEmergencyOptIn());
        profile.setPrivacyHideExactLocation(req.isPrivacyHideExactLocation());

        if (req.getLastDonationDate() != null) {
            if (req.getLastDonationDate().isAfter(LocalDate.now())) {
                throw new com.hemoconnect.exception.BusinessRuleException("Last donation date cannot be in the future");
            }
            profile.setLastDonationDate(req.getLastDonationDate());
            LocalDate nextEligible = req.getLastDonationDate().plusDays(profile.getConfiguredGapDays());
            profile.setNextEligibleDate(nextEligible);
            if (nextEligible.isAfter(LocalDate.now())) {
                profile.setScreeningStatus(ScreeningStatus.TEMPORARILY_DEFERRED);
                profile.setDeferralReason("Initial " + profile.getConfiguredGapDays() + "-day prototype donation gap active");
                profile.setDeferralUntilDate(nextEligible);
            } else if (profile.getScreeningStatus() == ScreeningStatus.TEMPORARILY_DEFERRED) {
                profile.setScreeningStatus(ScreeningStatus.PROTOTYPE_ELIGIBLE);
                profile.setDeferralReason(null);
                profile.setDeferralUntilDate(null);
            }
        }

        return donorMapper.toPrivateDto(donorProfileRepository.save(profile));
    }

    @Transactional
    public DonorProfileDto updateAvailability(Long userId, DonorAvailabilityRequest req) {
        DonorProfile profile = donorProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Donor profile not found"));
        profile.setAvailable(req.isAvailable());
        profile.setEmergencyOptIn(req.isEmergencyOptIn());
        return donorMapper.toPrivateDto(donorProfileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public DonorQrDto getMyQrCard(Long userId) {
        DonorProfile profile = donorProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Donor profile not found"));

        String qrPayload = String.format("HEMOCONNECT|DONOR|%s|%s|%s",
                profile.getDonorCode(), profile.getBloodGroup().name(), profile.getQrToken());
        DonorQrDto dto = new DonorQrDto();
        dto.setDonorCode(profile.getDonorCode());
        dto.setFullName(profile.getUser().getFullName());
        dto.setBloodGroup(profile.getBloodGroup());
        dto.setQrToken(profile.getQrToken());
        dto.setQrImageBase64DataUrl(qrCodeService.generateQrDataUrl(qrPayload, 240, 240));
        return dto;
    }

    @Transactional(readOnly = true)
    public PagedResponse<DonorPublicMapDto> searchDonors(
            CustomUserPrincipal principal,
            BloodGroup bloodGroup,
            ComponentType componentType,
            String city,
            boolean availableOnly,
            BigDecimal centerLat,
            BigDecimal centerLng,
            Integer radiusKm,
            Pageable pageable) {

        ensureVerifiedHospitalOrAdmin(principal);
        return queryPrivacySafeDonors(bloodGroup, componentType, city, availableOnly, centerLat, centerLng, radiusKm, pageable);
    }

    @Transactional(readOnly = true)
    public List<DonorPublicMapDto> getMapMarkers(
            BloodGroup bloodGroup,
            ComponentType componentType,
            String city,
            BigDecimal centerLat,
            BigDecimal centerLng,
            Integer radiusKm) {
        return queryPrivacySafeDonors(
                bloodGroup, componentType, city, true, centerLat, centerLng, radiusKm, Pageable.unpaged()
        ).getContent();
    }

    private PagedResponse<DonorPublicMapDto> queryPrivacySafeDonors(
            BloodGroup bloodGroup,
            ComponentType componentType,
            String city,
            boolean availableOnly,
            BigDecimal centerLat,
            BigDecimal centerLng,
            Integer radiusKm,
            Pageable pageable) {

        Set<BloodGroup> compatibleGroups = null;
        if (bloodGroup != null && componentType != null) {
            List<BloodCompatibility> rules = bloodCompatibilityRepository
                    .findByComponentTypeAndRecipientBloodGroupAndValidationStatusOrderByPriorityRankAsc(
                            componentType, bloodGroup, ValidationStatus.VALIDATED);
            compatibleGroups = rules.stream().map(BloodCompatibility::getDonorBloodGroup).collect(Collectors.toSet());
            compatibleGroups.add(bloodGroup);
        } else if (bloodGroup != null) {
            compatibleGroups = Set.of(bloodGroup);
        }

        List<DonorProfile> candidates = donorProfileRepository.findAllActiveWithUser();
        final Set<BloodGroup> filterGroups = compatibleGroups;

        List<DonorPublicMapDto> filtered = candidates.stream()
                .filter(d -> !availableOnly || d.isAvailable())
                .filter(d -> filterGroups == null || filterGroups.contains(d.getBloodGroup()))
                .filter(d -> city == null || city.isBlank() || d.getCity().toLowerCase().contains(city.trim().toLowerCase()))
                .map(d -> {
                    Double distKm = null;
                    if (centerLat != null && centerLng != null) {
                        distKm = GeoMaskingUtil.calculateHaversineKm(centerLat, centerLng, d.getLatitude(), d.getLongitude());
                    }
                    return donorMapper.toPublicMapDto(d, distKm);
                })
                .filter(dto -> radiusKm == null || dto.getApproxDistanceKm() == null || dto.getApproxDistanceKm() <= radiusKm)
                .sorted(Comparator.comparing(dto -> dto.getApproxDistanceKm() != null ? dto.getApproxDistanceKm() : 0.0))
                .toList();

        if (pageable.isUnpaged()) {
            PagedResponse<DonorPublicMapDto> resp = new PagedResponse<>();
            resp.setContent(filtered);
            resp.setPage(0);
            resp.setSize(filtered.size());
            resp.setTotalElements(filtered.size());
            resp.setTotalPages(1);
            resp.setLast(true);
            return resp;
        }

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), filtered.size());
        List<DonorPublicMapDto> slice = start >= filtered.size() ? List.of() : filtered.subList(start, end);
        Page<DonorPublicMapDto> page = new PageImpl<>(slice, pageable, filtered.size());
        return PagedResponse.from(page);
    }

    private void ensureVerifiedHospitalOrAdmin(CustomUserPrincipal principal) {
        if (principal.getRole() == UserRole.ADMIN) {
            return;
        }
        if (principal.getRole() == UserRole.HOSPITAL) {
            HospitalProfile hp = hospitalProfileRepository.findByUserId(principal.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Hospital profile not found"));
            if (hp.getVerificationStatus() != VerificationStatus.VERIFIED) {
                throw new UnauthorizedAccessException("Hospital account must be verified by an administrator before searching donors");
            }
            return;
        }
        throw new UnauthorizedAccessException("Only verified hospitals and administrators can search donor directory");
    }
}
