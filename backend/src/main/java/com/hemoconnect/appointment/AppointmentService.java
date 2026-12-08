package com.hemoconnect.appointment;

import com.hemoconnect.dto.common.PagedResponse;
import com.hemoconnect.entity.*;
import com.hemoconnect.entity.enums.*;
import com.hemoconnect.exception.BusinessRuleException;
import com.hemoconnect.exception.DuplicateResourceException;
import com.hemoconnect.exception.ResourceNotFoundException;
import com.hemoconnect.exception.UnauthorizedAccessException;
import com.hemoconnect.notification.NotificationService;
import com.hemoconnect.repository.*;
import com.hemoconnect.security.CustomUserPrincipal;
import com.hemoconnect.util.CodeGeneratorUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class AppointmentService {

    private static final List<AppointmentStatus> ACTIVE_APPOINTMENT_STATUSES =
            List.of(AppointmentStatus.SCHEDULED, AppointmentStatus.CONFIRMED);
    private static final int MAX_DONORS_PER_SLOT = 10;

    private final DonorAppointmentRepository appointmentRepository;
    private final DonorProfileRepository donorProfileRepository;
    private final HospitalProfileRepository hospitalProfileRepository;
    private final BloodRequestRepository bloodRequestRepository;
    private final CampaignRepository campaignRepository;
    private final NotificationService notificationService;

    public AppointmentService(
            DonorAppointmentRepository appointmentRepository,
            DonorProfileRepository donorProfileRepository,
            HospitalProfileRepository hospitalProfileRepository,
            BloodRequestRepository bloodRequestRepository,
            CampaignRepository campaignRepository,
            NotificationService notificationService) {
        this.appointmentRepository = appointmentRepository;
        this.donorProfileRepository = donorProfileRepository;
        this.hospitalProfileRepository = hospitalProfileRepository;
        this.bloodRequestRepository = bloodRequestRepository;
        this.campaignRepository = campaignRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public AppointmentDto bookAppointment(Long userId, BookAppointmentRequest req) {
        DonorProfile donor = donorProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Donor profile not found"));

        HospitalProfile hospital = hospitalProfileRepository.findById(req.getHospitalId())
                .orElseThrow(() -> new ResourceNotFoundException("Hospital not found"));

        if (hospital.getVerificationStatus() != VerificationStatus.VERIFIED) {
            throw new BusinessRuleException("Appointments can only be booked with verified hospitals");
        }

        if (donor.getScreeningStatus() == ScreeningStatus.PERMANENTLY_DEFERRED) {
            throw new BusinessRuleException("Donor is permanently deferred from donation");
        }

        // Duplicate-booking prevention (both same-day and any open active appointment)
        if (appointmentRepository.existsByDonorIdAndAppointmentDateAndStatusIn(
                donor.getId(), req.getAppointmentDate(), ACTIVE_APPOINTMENT_STATUSES)) {
            throw new DuplicateResourceException("You already have an active appointment scheduled on " + req.getAppointmentDate());
        }
        if (appointmentRepository.existsByDonorIdAndStatusIn(donor.getId(), ACTIVE_APPOINTMENT_STATUSES)) {
            throw new DuplicateResourceException("You already have an active upcoming appointment. Please complete or cancel it before booking another.");
        }

        // Configurable prototype gap validation relative to appointment date
        if (donor.getLastDonationDate() != null) {
            LocalDate nextEligible = donor.getLastDonationDate().plusDays(donor.getConfiguredGapDays());
            if (req.getAppointmentDate().isBefore(nextEligible)) {
                throw new BusinessRuleException("Earliest prototype-eligible appointment date based on your "
                        + donor.getConfiguredGapDays() + "-day gap is " + nextEligible);
            }
        }

        // Slot capacity check
        long slotCount = appointmentRepository.countByHospitalIdAndAppointmentDateAndTimeSlotAndStatusIn(
                hospital.getId(), req.getAppointmentDate(), req.getTimeSlot().trim(), ACTIVE_APPOINTMENT_STATUSES);
        if (slotCount >= MAX_DONORS_PER_SLOT) {
            throw new BusinessRuleException("Selected time slot is full. Please choose another time slot.");
        }

        DonorAppointment appt = new DonorAppointment();
        appt.setAppointmentCode(CodeGeneratorUtil.generateCode("HC-APT"));
        appt.setDonor(donor);
        appt.setHospital(hospital);
        if (req.getRequestId() != null) {
            appt.setRequest(bloodRequestRepository.findById(req.getRequestId())
                    .orElseThrow(() -> new ResourceNotFoundException("Referenced blood request not found")));
        }
        if (req.getCampaignId() != null) {
            appt.setCampaign(campaignRepository.findById(req.getCampaignId())
                    .orElseThrow(() -> new ResourceNotFoundException("Referenced campaign not found")));
        }
        appt.setAppointmentDate(req.getAppointmentDate());
        appt.setTimeSlot(req.getTimeSlot().trim());
        appt.setComponentType(req.getComponentType() != null ? req.getComponentType() : ComponentType.WHOLE_BLOOD);
        appt.setStatus(AppointmentStatus.SCHEDULED);
        appt.setNotes(req.getNotes());
        appt = appointmentRepository.save(appt);

        notificationService.notifyUser(
                donor.getUser(),
                "Appointment Scheduled: " + appt.getAppointmentCode(),
                "Your donation appointment at " + hospital.getHospitalName() + " on " + appt.getAppointmentDate()
                        + " (" + appt.getTimeSlot() + ") has been scheduled. Final clinical eligibility will be verified on arrival.",
                NotificationType.APPOINTMENT,
                NotificationChannel.MULTI,
                "DONOR_APPOINTMENT",
                appt.getId()
        );

        notificationService.notifyUser(
                hospital.getUser(),
                "New Donor Appointment: " + appt.getAppointmentCode(),
                "Donor " + donor.getDonorCode() + " (" + donor.getBloodGroup().getLabel() + ") booked "
                        + appt.getAppointmentDate() + " [" + appt.getTimeSlot() + "].",
                NotificationType.APPOINTMENT,
                NotificationChannel.WEBSOCKET,
                "DONOR_APPOINTMENT",
                appt.getId()
        );

        return toDto(appt);
    }

    @Transactional(readOnly = true)
    public PagedResponse<AppointmentDto> getMyAppointments(Long userId, Pageable pageable) {
        DonorProfile donor = donorProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Donor profile not found"));
        Page<DonorAppointment> page = appointmentRepository.findByDonorId(donor.getId(), pageable);
        return PagedResponse.from(page.map(this::toDto));
    }

    @Transactional(readOnly = true)
    public PagedResponse<AppointmentDto> getHospitalAppointments(Long userId, Pageable pageable) {
        HospitalProfile hospital = hospitalProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Hospital profile not found"));
        Page<DonorAppointment> page = appointmentRepository.findByHospitalId(hospital.getId(), pageable);
        return PagedResponse.from(page.map(this::toDto));
    }

    @Transactional
    public AppointmentDto updateStatus(CustomUserPrincipal principal, Long appointmentId, UpdateAppointmentStatusRequest req) {
        DonorAppointment appt = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));

        if (principal.getRole() == UserRole.DONOR) {
            if (!appt.getDonor().getUser().getId().equals(principal.getId())) {
                throw new UnauthorizedAccessException("Cannot modify another donor's appointment");
            }
            if (req.getStatus() != AppointmentStatus.CANCELLED) {
                throw new UnauthorizedAccessException("Donors may only cancel their appointments");
            }
        } else if (principal.getRole() == UserRole.HOSPITAL) {
            if (!appt.getHospital().getUser().getId().equals(principal.getId())) {
                throw new UnauthorizedAccessException("Cannot modify another hospital's appointment");
            }
        }

        appt.setStatus(req.getStatus());
        if (req.getStatus() == AppointmentStatus.CANCELLED) {
            appt.setCancelledReason(req.getReason());
        }
        appt = appointmentRepository.save(appt);

        notificationService.notifyUser(
                appt.getDonor().getUser(),
                "Appointment Updated: " + appt.getAppointmentCode(),
                "Your appointment status is now " + appt.getStatus().name()
                        + (req.getReason() != null ? " (" + req.getReason() + ")" : ""),
                NotificationType.APPOINTMENT,
                NotificationChannel.WEBSOCKET,
                "DONOR_APPOINTMENT",
                appt.getId()
        );

        return toDto(appt);
    }

    private AppointmentDto toDto(DonorAppointment entity) {
        AppointmentDto dto = new AppointmentDto();
        dto.setId(entity.getId());
        dto.setAppointmentCode(entity.getAppointmentCode());
        dto.setDonorId(entity.getDonor().getId());
        dto.setDonorCode(entity.getDonor().getDonorCode());
        dto.setDonorName(entity.getDonor().getUser().getFullName());
        dto.setHospitalId(entity.getHospital().getId());
        dto.setHospitalName(entity.getHospital().getHospitalName());
        dto.setHospitalCity(entity.getHospital().getCity());
        dto.setRequestId(entity.getRequest() != null ? entity.getRequest().getId() : null);
        dto.setCampaignId(entity.getCampaign() != null ? entity.getCampaign().getId() : null);
        dto.setAppointmentDate(entity.getAppointmentDate());
        dto.setTimeSlot(entity.getTimeSlot());
        dto.setComponentType(entity.getComponentType());
        dto.setStatus(entity.getStatus());
        dto.setNotes(entity.getNotes());
        dto.setCancelledReason(entity.getCancelledReason());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }
}
