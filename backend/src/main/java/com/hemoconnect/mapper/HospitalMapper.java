package com.hemoconnect.mapper;

import com.hemoconnect.dto.hospital.HospitalProfileDto;
import com.hemoconnect.entity.HospitalProfile;
import org.springframework.stereotype.Component;

@Component
public class HospitalMapper {

    public HospitalProfileDto toDto(HospitalProfile entity) {
        HospitalProfileDto dto = new HospitalProfileDto();
        dto.setId(entity.getId());
        dto.setUserId(entity.getUser().getId());
        dto.setHospitalCode(entity.getHospitalCode());
        dto.setHospitalName(entity.getHospitalName());
        dto.setRegistrationNumber(entity.getRegistrationNumber());
        dto.setHospitalType(entity.getHospitalType());
        dto.setHasBloodBank(entity.isHasBloodBank());
        dto.setContactPersonName(entity.getContactPersonName());
        dto.setEmail(entity.getUser().getEmail());
        dto.setEmergencyPhone(entity.getEmergencyPhone());
        dto.setAddressLine(entity.getAddressLine());
        dto.setCity(entity.getCity());
        dto.setState(entity.getState());
        dto.setPostalCode(entity.getPostalCode());
        dto.setLatitude(entity.getLatitude());
        dto.setLongitude(entity.getLongitude());
        dto.setVerificationStatus(entity.getVerificationStatus());
        dto.setVerifiedAt(entity.getVerifiedAt());
        dto.setRejectionReason(entity.getRejectionReason());
        dto.setLowStockThresholdUnits(entity.getLowStockThresholdUnits());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }
}
