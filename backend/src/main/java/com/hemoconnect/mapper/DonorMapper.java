package com.hemoconnect.mapper;

import com.hemoconnect.dto.donor.DonorProfileDto;
import com.hemoconnect.dto.donor.DonorPublicMapDto;
import com.hemoconnect.entity.DonorProfile;
import org.springframework.stereotype.Component;

@Component
public class DonorMapper {

    public DonorProfileDto toPrivateDto(DonorProfile entity) {
        DonorProfileDto dto = new DonorProfileDto();
        dto.setId(entity.getId());
        dto.setUserId(entity.getUser().getId());
        dto.setFullName(entity.getUser().getFullName());
        dto.setEmail(entity.getUser().getEmail());
        dto.setPhone(entity.getUser().getPhone());
        dto.setDonorCode(entity.getDonorCode());
        dto.setBloodGroup(entity.getBloodGroup());
        dto.setDateOfBirth(entity.getDateOfBirth());
        dto.setGender(entity.getGender());
        dto.setWeightKg(entity.getWeightKg());
        dto.setAddressLine(entity.getAddressLine());
        dto.setCity(entity.getCity());
        dto.setState(entity.getState());
        dto.setPostalCode(entity.getPostalCode());
        dto.setLatitude(entity.getLatitude());
        dto.setLongitude(entity.getLongitude());
        dto.setApproxLatitude(entity.getApproxLatitude());
        dto.setApproxLongitude(entity.getApproxLongitude());
        dto.setAvailable(entity.isAvailable());
        dto.setEmergencyOptIn(entity.isEmergencyOptIn());
        dto.setLastDonationDate(entity.getLastDonationDate());
        dto.setConfiguredGapDays(entity.getConfiguredGapDays());
        dto.setNextEligibleDate(entity.getNextEligibleDate());
        dto.setScreeningStatus(entity.getScreeningStatus());
        dto.setDeferralReason(entity.getDeferralReason());
        dto.setDeferralUntilDate(entity.getDeferralUntilDate());
        dto.setTotalDonations(entity.getTotalDonations());
        dto.setQrToken(entity.getQrToken());
        dto.setPrivacyHideExactLocation(entity.isPrivacyHideExactLocation());
        return dto;
    }

    public DonorPublicMapDto toPublicMapDto(DonorProfile entity, Double approxDistanceKm) {
        DonorPublicMapDto dto = new DonorPublicMapDto();
        dto.setDonorId(entity.getId());
        dto.setDonorCode(entity.getDonorCode());
        dto.setBloodGroup(entity.getBloodGroup());
        dto.setCity(entity.getCity());
        dto.setState(entity.getState());
        dto.setApproxLatitude(entity.getApproxLatitude());
        dto.setApproxLongitude(entity.getApproxLongitude());
        dto.setAvailable(entity.isAvailable());
        dto.setEmergencyOptIn(entity.isEmergencyOptIn());
        dto.setScreeningStatus(entity.getScreeningStatus());
        dto.setTotalDonations(entity.getTotalDonations());
        dto.setApproxDistanceKm(approxDistanceKm);
        return dto;
    }
}
