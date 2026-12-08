package com.hemoconnect.service;

import com.hemoconnect.dto.common.PagedResponse;
import com.hemoconnect.dto.request.*;
import com.hemoconnect.entity.*;
import com.hemoconnect.entity.enums.*;
import com.hemoconnect.event.EmergencyAlertTriggeredEvent;
import com.hemoconnect.event.MatchResponseEvent;
import com.hemoconnect.exception.BusinessRuleException;
import com.hemoconnect.exception.ResourceNotFoundException;
import com.hemoconnect.exception.UnauthorizedAccessException;
import com.hemoconnect.matching.DonorMatchingService;
import com.hemoconnect.repository.*;
import com.hemoconnect.security.CustomUserPrincipal;
import com.hemoconnect.util.CodeGeneratorUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class BloodRequestService {

    private static final List<RequestStatus> ACTIVE_STATUSES = List.of(
            RequestStatus.OPEN, RequestStatus.MATCHING, RequestStatus.IN_PROGRESS, RequestStatus.PARTIALLY_FULFILLED);

    private final BloodRequestRepository bloodRequestRepository;
    private final HospitalProfileRepository hospitalProfileRepository;
    private final DonorProfileRepository donorProfileRepository;
    private final DonorMatchRepository donorMatchRepository;
    private final EmergencyAlertRepository emergencyAlertRepository;
    private final UserRepository userRepository;
    private final DonorMatchingService donorMatchingService;
    private final AuditLogService auditLogService;
    private final ApplicationEventPublisher eventPublisher;

    public BloodRequestService(
            BloodRequestRepository bloodRequestRepository,
            HospitalProfileRepository hospitalProfileRepository,
            DonorProfileRepository donorProfileRepository,
            DonorMatchRepository donorMatchRepository,
            EmergencyAlertRepository emergencyAlertRepository,
            UserRepository userRepository,
            DonorMatchingService donorMatchingService,
            AuditLogService auditLogService,
            ApplicationEventPublisher eventPublisher) {
        this.bloodRequestRepository = bloodRequestRepository;
        this.hospitalProfileRepository = hospitalProfileRepository;
        this.donorProfileRepository = donorProfileRepository;
        this.donorMatchRepository = donorMatchRepository;
        this.emergencyAlertRepository = emergencyAlertRepository;
        this.userRepository = userRepository;
        this.donorMatchingService = donorMatchingService;
        this.auditLogService = auditLogService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public BloodRequestDto createRequest(Long userId, CreateBloodRequestDto dto, HttpServletRequest httpRequest) {
        HospitalProfile hospital = hospitalProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Hospital profile not found"));

        if (hospital.getVerificationStatus() != VerificationStatus.VERIFIED) {
            throw new UnauthorizedAccessException("Only verified hospitals can raise blood requests");
        }

        int radius = normalizeRadius(dto.getSearchRadiusKm());
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime deadline = switch (dto.getUrgencyLevel()) {
            case CRITICAL -> now.plusHours(2);
            case URGENT -> now.plusHours(6);
            case NORMAL -> now.plusHours(24);
        };
        if (dto.getRequiredBy().isBefore(deadline)) {
            deadline = dto.getRequiredBy();
        }

        BloodRequest request = new BloodRequest();
        request.setRequestCode(CodeGeneratorUtil.generateCode("HC-REQ"));
        request.setHospital(hospital);
        request.setRequestedByUser(hospital.getUser());
        request.setBloodGroup(dto.getBloodGroup());
        request.setComponentType(dto.getComponentType());
        request.setUnitsRequired(dto.getUnitsRequired());
        request.setUrgencyLevel(dto.getUrgencyLevel());
        request.setSearchRadiusKm(radius);
        request.setEscalationLevel(1);
        request.setStatus(RequestStatus.MATCHING);
        request.setPatientReferenceCode(dto.getPatientReferenceCode());
        request.setClinicalIndication(dto.getClinicalIndication());
        request.setRequiredBy(dto.getRequiredBy());
        request.setResponseDeadline(deadline);
        request = bloodRequestRepository.save(request);

        List<DonorMatch> matches = donorMatchingService.generateMatchesForRequest(request);
        createAlertTier(request, 1, radius, matches.size());

        auditLogService.logEvent(
                hospital.getUser(),
                "BLOOD_REQUEST_CREATED",
                "BLOOD_REQUEST",
                request.getId(),
                Map.of("requestCode", request.getRequestCode(), "component", request.getComponentType().name(),
                        "bloodGroup", request.getBloodGroup().name(), "matchedDonors", matches.size()),
                AuditSeverity.INFO,
                httpRequest
        );

        eventPublisher.publishEvent(new EmergencyAlertTriggeredEvent(request, matches, 1, radius));
        return toDto(request);
    }

    @Transactional
    public BloodRequestDto escalateRequest(Long userId, Long requestId, HttpServletRequest httpRequest) {
        BloodRequest request = bloodRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Blood request not found"));

        User actor = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (actor.getRole() == UserRole.HOSPITAL && !request.getHospital().getUser().getId().equals(userId)) {
            throw new UnauthorizedAccessException("Cannot escalate another hospital's blood request");
        }
        if (!ACTIVE_STATUSES.contains(request.getStatus())) {
            throw new BusinessRuleException("Only active blood requests can be escalated");
        }

        int nextRadius = nextEscalationRadius(request.getSearchRadiusKm());
        if (nextRadius == request.getSearchRadiusKm()) {
            throw new BusinessRuleException("Request is already at maximum escalation radius (" + nextRadius + " km)");
        }

        request.setSearchRadiusKm(nextRadius);
        request.setEscalationLevel(request.getEscalationLevel() + 1);
        request.setEscalatedAt(LocalDateTime.now());
        request = bloodRequestRepository.save(request);

        List<DonorMatch> newMatches = donorMatchingService.generateMatchesForRequest(request);
        createAlertTier(request, request.getEscalationLevel(), nextRadius, newMatches.size());

        auditLogService.logEvent(
                actor,
                "BLOOD_REQUEST_ESCALATED",
                "BLOOD_REQUEST",
                request.getId(),
                Map.of("newRadiusKm", nextRadius, "escalationLevel", request.getEscalationLevel(), "newMatches", newMatches.size()),
                AuditSeverity.WARN,
                httpRequest
        );

        eventPublisher.publishEvent(new EmergencyAlertTriggeredEvent(request, newMatches, request.getEscalationLevel(), nextRadius));
        return toDto(request);
    }

    @Transactional
    public BloodRequestDto updateRequestStatus(Long userId, Long requestId, UpdateRequestStatusDto dto) {
        BloodRequest request = bloodRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Blood request not found"));

        User actor = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (actor.getRole() == UserRole.HOSPITAL && !request.getHospital().getUser().getId().equals(userId)) {
            throw new UnauthorizedAccessException("Cannot update another hospital's request");
        }

        if (dto.getUnitsFulfilled() != null) {
            if (dto.getUnitsFulfilled() > request.getUnitsRequired()) {
                throw new BusinessRuleException("Units fulfilled cannot exceed units required");
            }
            request.setUnitsFulfilled(dto.getUnitsFulfilled());
            if (dto.getUnitsFulfilled() == request.getUnitsRequired()) {
                request.setStatus(RequestStatus.FULFILLED);
                request.setFulfilledAt(LocalDateTime.now());
            } else if (dto.getUnitsFulfilled() > 0) {
                request.setStatus(RequestStatus.PARTIALLY_FULFILLED);
            }
        }
        if (dto.getStatus() != null) {
            request.setStatus(dto.getStatus());
            if (dto.getStatus() == RequestStatus.FULFILLED && request.getFulfilledAt() == null) {
                request.setFulfilledAt(LocalDateTime.now());
                request.setUnitsFulfilled(request.getUnitsRequired());
            }
        }

        if (request.getStatus() == RequestStatus.FULFILLED || request.getStatus() == RequestStatus.CANCELLED) {
            emergencyAlertRepository.findByRequestIdOrderByTriggeredAtDesc(request.getId())
                    .stream()
                    .filter(a -> a.getStatus() == AlertStatus.ACTIVE || a.getStatus() == AlertStatus.ESCALATED)
                    .forEach(a -> {
                        a.setStatus(AlertStatus.RESOLVED);
                        a.setResolvedAt(LocalDateTime.now());
                        emergencyAlertRepository.save(a);
                    });
        }

        return toDto(bloodRequestRepository.save(request));
    }

    @Transactional(readOnly = true)
    public PagedResponse<BloodRequestDto> listRequests(CustomUserPrincipal principal, Pageable pageable) {
        Page<BloodRequest> page;
        if (principal.getRole() == UserRole.HOSPITAL) {
            HospitalProfile hp = hospitalProfileRepository.findByUserId(principal.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Hospital profile not found"));
            page = bloodRequestRepository.findByHospitalId(hp.getId(), pageable);
        } else if (principal.getRole() == UserRole.DONOR) {
            page = bloodRequestRepository.findByStatusIn(ACTIVE_STATUSES, pageable);
        } else {
            page = bloodRequestRepository.findAll(pageable);
        }
        return PagedResponse.from(page.map(this::toDto));
    }

    @Transactional(readOnly = true)
    public BloodRequestDto getRequestById(Long requestId) {
        BloodRequest request = bloodRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Blood request not found"));
        return toDto(request);
    }

    @Transactional(readOnly = true)
    public List<DonorMatchDto> getMatchesForRequest(CustomUserPrincipal principal, Long requestId) {
        BloodRequest request = bloodRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Blood request not found"));

        if (principal.getRole() == UserRole.HOSPITAL && !request.getHospital().getUser().getId().equals(principal.getId())) {
            throw new UnauthorizedAccessException("Cannot view matches for another hospital's request");
        }

        boolean canSeeDisclosedContact = principal.getRole() == UserRole.HOSPITAL || principal.getRole() == UserRole.ADMIN;
        return donorMatchRepository.findByRequestIdOrderByTotalMatchScoreDesc(requestId)
                .stream()
                .map(m -> donorMatchingService.toDto(m, canSeeDisclosedContact))
                .toList();
    }

    @Transactional(readOnly = true)
    public PagedResponse<DonorMatchDto> getMyDonorAlerts(Long userId, Pageable pageable) {
        DonorProfile donor = donorProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Donor profile not found"));
        return PagedResponse.from(
                donorMatchRepository.findByDonorId(donor.getId(), pageable)
                        .map(m -> donorMatchingService.toDto(m, true))
        );
    }

    @Transactional
    public DonorMatchDto respondToMatch(Long userId, Long matchId, MatchResponseRequest req) {
        DonorProfile donor = donorProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Donor profile not found"));
        DonorMatch match = donorMatchRepository.findById(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Donor match not found"));

        if (!match.getDonor().getId().equals(donor.getId())) {
            throw new UnauthorizedAccessException("Cannot respond to another donor's alert");
        }
        if (match.getMatchStatus() == MatchStatus.COMPLETED || match.getMatchStatus() == MatchStatus.CANCELLED) {
            throw new BusinessRuleException("This match is already closed");
        }

        match.setRespondedAt(LocalDateTime.now());
        match.setDonorResponseNote(req.getNote());

        if (Boolean.TRUE.equals(req.getAccepted())) {
            match.setMatchStatus(MatchStatus.ACCEPTED);
            match.setContactDisclosed(true);

            BloodRequest br = match.getRequest();
            if (br.getStatus() == RequestStatus.OPEN || br.getStatus() == RequestStatus.MATCHING) {
                br.setStatus(RequestStatus.IN_PROGRESS);
                bloodRequestRepository.save(br);
            }

            emergencyAlertRepository.findByRequestIdOrderByTriggeredAtDesc(br.getId()).stream()
                    .findFirst()
                    .ifPresent(alert -> {
                        alert.setAcceptedCount(alert.getAcceptedCount() + 1);
                        emergencyAlertRepository.save(alert);
                    });
        } else {
            match.setMatchStatus(MatchStatus.REJECTED);
            match.setContactDisclosed(false);
        }

        match = donorMatchRepository.save(match);
        eventPublisher.publishEvent(new MatchResponseEvent(match));
        return donorMatchingService.toDto(match, true);
    }

    private void createAlertTier(BloodRequest request, int tier, int radiusKm, int targetedCount) {
        EmergencyAlert alert = new EmergencyAlert();
        alert.setRequest(request);
        alert.setEscalationTier(tier);
        alert.setRadiusKm(radiusKm);
        alert.setAlertTitle(String.format("%s %s %s Needed (%d km)",
                request.getUrgencyLevel().name(),
                request.getBloodGroup().getLabel(),
                request.getComponentType().name(),
                radiusKm));
        alert.setAlertMessage(String.format("%s (%s) urgently requires %d unit(s) of %s %s.",
                request.getHospital().getHospitalName(),
                request.getHospital().getCity(),
                request.getUnitsRequired(),
                request.getBloodGroup().getLabel(),
                request.getComponentType().name()));
        alert.setTargetedDonorCount(targetedCount);
        alert.setStatus(tier > 1 ? AlertStatus.ESCALATED : AlertStatus.ACTIVE);
        alert.setExpiresAt(request.getResponseDeadline());
        emergencyAlertRepository.save(alert);
    }

    private int normalizeRadius(Integer radiusKm) {
        if (radiusKm == null) return 10;
        if (radiusKm <= 5) return 5;
        if (radiusKm <= 10) return 10;
        if (radiusKm <= 25) return 25;
        return 50;
    }

    private int nextEscalationRadius(int current) {
        if (current < 10) return 10;
        if (current < 25) return 25;
        if (current < 50) return 50;
        if (current < 100) return 100;
        return current;
    }

    private BloodRequestDto toDto(BloodRequest entity) {
        BloodRequestDto dto = new BloodRequestDto();
        dto.setId(entity.getId());
        dto.setRequestCode(entity.getRequestCode());
        dto.setHospitalId(entity.getHospital().getId());
        dto.setHospitalName(entity.getHospital().getHospitalName());
        dto.setHospitalCity(entity.getHospital().getCity());
        dto.setHospitalLatitude(entity.getHospital().getLatitude());
        dto.setHospitalLongitude(entity.getHospital().getLongitude());
        dto.setBloodGroup(entity.getBloodGroup());
        dto.setComponentType(entity.getComponentType());
        dto.setUnitsRequired(entity.getUnitsRequired());
        dto.setUnitsFulfilled(entity.getUnitsFulfilled());
        dto.setUrgencyLevel(entity.getUrgencyLevel());
        dto.setSearchRadiusKm(entity.getSearchRadiusKm());
        dto.setEscalationLevel(entity.getEscalationLevel());
        dto.setEscalatedAt(entity.getEscalatedAt());
        dto.setStatus(entity.getStatus());
        dto.setPatientReferenceCode(entity.getPatientReferenceCode());
        dto.setClinicalIndication(entity.getClinicalIndication());
        dto.setRequiredBy(entity.getRequiredBy());
        dto.setResponseDeadline(entity.getResponseDeadline());
        dto.setFulfilledAt(entity.getFulfilledAt());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setMatchedDonorsCount(donorMatchRepository.findByRequestIdOrderByTotalMatchScoreDesc(entity.getId()).size());
        dto.setAcceptedDonorsCount(donorMatchRepository.countByRequestIdAndMatchStatus(entity.getId(), MatchStatus.ACCEPTED));
        return dto;
    }
}
