package com.hemoconnect.service;

import com.hemoconnect.dto.common.PagedResponse;
import com.hemoconnect.dto.hospital.HospitalProfileDto;
import com.hemoconnect.dto.hospital.HospitalUpdateRequest;
import com.hemoconnect.dto.hospital.HospitalVerificationRequest;
import com.hemoconnect.entity.HospitalProfile;
import com.hemoconnect.entity.Notification;
import com.hemoconnect.entity.User;
import com.hemoconnect.entity.enums.*;
import com.hemoconnect.exception.BusinessRuleException;
import com.hemoconnect.exception.ResourceNotFoundException;
import com.hemoconnect.mapper.HospitalMapper;
import com.hemoconnect.repository.HospitalProfileRepository;
import com.hemoconnect.repository.NotificationRepository;
import com.hemoconnect.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class HospitalService {

    private final HospitalProfileRepository hospitalProfileRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;
    private final HospitalMapper hospitalMapper;
    private final AuditLogService auditLogService;

    public HospitalService(
            HospitalProfileRepository hospitalProfileRepository,
            UserRepository userRepository,
            NotificationRepository notificationRepository,
            HospitalMapper hospitalMapper,
            AuditLogService auditLogService) {
        this.hospitalProfileRepository = hospitalProfileRepository;
        this.userRepository = userRepository;
        this.notificationRepository = notificationRepository;
        this.hospitalMapper = hospitalMapper;
        this.auditLogService = auditLogService;
    }

    @Transactional(readOnly = true)
    public HospitalProfileDto getMyHospitalProfile(Long userId) {
        HospitalProfile hp = hospitalProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Hospital profile not found"));
        return hospitalMapper.toDto(hp);
    }

    @Transactional
    public HospitalProfileDto updateMyHospitalProfile(Long userId, HospitalUpdateRequest req) {
        HospitalProfile hp = hospitalProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Hospital profile not found"));

        hp.setContactPersonName(req.getContactPersonName().trim());
        hp.setEmergencyPhone(req.getEmergencyPhone().trim());
        hp.setAddressLine(req.getAddressLine().trim());
        hp.setCity(req.getCity().trim());
        hp.setState(req.getState().trim());
        hp.setPostalCode(req.getPostalCode().trim());
        hp.setLatitude(req.getLatitude());
        hp.setLongitude(req.getLongitude());
        hp.setLowStockThresholdUnits(req.getLowStockThresholdUnits());

        return hospitalMapper.toDto(hospitalProfileRepository.save(hp));
    }

    @Transactional(readOnly = true)
    public List<HospitalProfileDto> listVerifiedHospitals() {
        return hospitalProfileRepository.findByVerificationStatus(VerificationStatus.VERIFIED)
                .stream()
                .map(hospitalMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public PagedResponse<HospitalProfileDto> listHospitalsForAdmin(VerificationStatus status, Pageable pageable) {
        Page<HospitalProfile> page = (status != null)
                ? hospitalProfileRepository.findByVerificationStatus(status, pageable)
                : hospitalProfileRepository.findAll(pageable);
        return PagedResponse.from(page.map(hospitalMapper::toDto));
    }

    @Transactional
    public HospitalProfileDto verifyHospital(
            Long adminUserId,
            Long hospitalId,
            HospitalVerificationRequest req,
            HttpServletRequest httpRequest) {

        User admin = userRepository.findById(adminUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin user not found"));
        HospitalProfile hp = hospitalProfileRepository.findById(hospitalId)
                .orElseThrow(() -> new ResourceNotFoundException("Hospital profile not found"));

        if (req.getVerificationStatus() == VerificationStatus.REJECTED
                && (req.getRejectionReason() == null || req.getRejectionReason().isBlank())) {
            throw new BusinessRuleException("A rejection reason is required when rejecting a hospital");
        }

        hp.setVerificationStatus(req.getVerificationStatus());
        hp.setVerifiedByAdmin(admin);
        hp.setVerifiedAt(LocalDateTime.now());
        hp.setRejectionReason(req.getRejectionReason());

        User hospitalUser = hp.getUser();
        if (req.getVerificationStatus() == VerificationStatus.VERIFIED) {
            hospitalUser.setAccountStatus(AccountStatus.ACTIVE);
            hp.setRejectionReason(null);
        } else if (req.getVerificationStatus() == VerificationStatus.REJECTED
                || req.getVerificationStatus() == VerificationStatus.SUSPENDED) {
            hospitalUser.setAccountStatus(AccountStatus.SUSPENDED);
        } else {
            hospitalUser.setAccountStatus(AccountStatus.PENDING_VERIFICATION);
        }

        userRepository.save(hospitalUser);
        hp = hospitalProfileRepository.save(hp);

        Notification notif = new Notification();
        notif.setUser(hospitalUser);
        notif.setTitle("Hospital Verification Status: " + req.getVerificationStatus().name());
        notif.setMessage(req.getVerificationStatus() == VerificationStatus.VERIFIED
                ? "Your hospital profile (" + hp.getHospitalName() + ") has been verified by an administrator. You can now raise emergency requests and manage blood inventory."
                : "Your hospital verification status was updated to " + req.getVerificationStatus().name()
                  + (req.getRejectionReason() != null ? ". Reason: " + req.getRejectionReason() : ""));
        notif.setNotificationType(NotificationType.HOSPITAL_VERIFICATION);
        notif.setChannel(NotificationChannel.IN_APP);
        notif.setReferenceType("HOSPITAL_PROFILE");
        notif.setReferenceId(hp.getId());
        notificationRepository.save(notif);

        auditLogService.logEvent(
                admin,
                "HOSPITAL_VERIFICATION_UPDATED",
                "HOSPITAL_PROFILE",
                hp.getId(),
                Map.of("hospitalCode", hp.getHospitalCode(), "status", req.getVerificationStatus().name()),
                AuditSeverity.INFO,
                httpRequest
        );

        return hospitalMapper.toDto(hp);
    }
}
