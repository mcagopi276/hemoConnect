package com.hemoconnect.campaign;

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

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CampaignService {

    private final CampaignRepository campaignRepository;
    private final CampaignRegistrationRepository registrationRepository;
    private final HospitalProfileRepository hospitalProfileRepository;
    private final DonorProfileRepository donorProfileRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public CampaignService(
            CampaignRepository campaignRepository,
            CampaignRegistrationRepository registrationRepository,
            HospitalProfileRepository hospitalProfileRepository,
            DonorProfileRepository donorProfileRepository,
            UserRepository userRepository,
            NotificationService notificationService) {
        this.campaignRepository = campaignRepository;
        this.registrationRepository = registrationRepository;
        this.hospitalProfileRepository = hospitalProfileRepository;
        this.donorProfileRepository = donorProfileRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public CampaignDto createCampaign(CustomUserPrincipal principal, CreateCampaignRequest req) {
        if (!req.getEndDatetime().isAfter(req.getStartDatetime())) {
            throw new BusinessRuleException("Campaign end date/time must be after start date/time");
        }

        User creator = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        HospitalProfile organizer = null;
        if (principal.getRole() == UserRole.HOSPITAL) {
            organizer = hospitalProfileRepository.findByUserId(principal.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Hospital profile not found"));
            if (organizer.getVerificationStatus() != VerificationStatus.VERIFIED) {
                throw new UnauthorizedAccessException("Only verified hospitals can organize campaigns");
            }
        }

        Campaign campaign = new Campaign();
        campaign.setCampaignCode(CodeGeneratorUtil.generateCode("HC-CMP"));
        campaign.setOrganizerHospital(organizer);
        campaign.setCreatedByUser(creator);
        campaign.setTitle(req.getTitle().trim());
        campaign.setDescription(req.getDescription().trim());
        campaign.setVenueName(req.getVenueName().trim());
        campaign.setAddressLine(req.getAddressLine().trim());
        campaign.setCity(req.getCity().trim());
        campaign.setState(req.getState().trim());
        campaign.setLatitude(req.getLatitude());
        campaign.setLongitude(req.getLongitude());
        campaign.setStartDatetime(req.getStartDatetime());
        campaign.setEndDatetime(req.getEndDatetime());
        campaign.setTargetUnits(req.getTargetUnits());
        campaign.setStatus(req.getStartDatetime().isBefore(LocalDateTime.now()) ? CampaignStatus.ACTIVE : CampaignStatus.UPCOMING);

        return toDto(campaignRepository.save(campaign));
    }

    @Transactional(readOnly = true)
    public PagedResponse<CampaignDto> listCampaigns(CampaignStatus status, String city, Pageable pageable) {
        Page<Campaign> page;
        if (status != null) {
            page = campaignRepository.findByStatus(status, pageable);
        } else if (city != null && !city.isBlank()) {
            page = campaignRepository.findByCityIgnoreCase(city.trim(), pageable);
        } else {
            page = campaignRepository.findAll(pageable);
        }
        return PagedResponse.from(page.map(this::toDto));
    }

    @Transactional(readOnly = true)
    public CampaignDto getCampaignById(Long id) {
        return toDto(campaignRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign not found")));
    }

    @Transactional
    public CampaignDto updateCampaignStatus(CustomUserPrincipal principal, Long campaignId, CampaignStatus status) {
        if (status == null) {
            throw new BusinessRuleException("Campaign status is required");
        }
        Campaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign not found"));
        ensureCanManageCampaign(principal, campaign);
        campaign.setStatus(status);
        return toDto(campaignRepository.save(campaign));
    }

    @Transactional
    public CampaignRegistrationDto registerDonor(Long userId, Long campaignId, String preferredSlot) {
        DonorProfile donor = donorProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Donor profile not found"));
        Campaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign not found"));

        if (campaign.getStatus() == CampaignStatus.CANCELLED || campaign.getStatus() == CampaignStatus.COMPLETED) {
            throw new BusinessRuleException("Campaign is not open for registration");
        }
        if (registrationRepository.existsByCampaignIdAndDonorId(campaignId, donor.getId())) {
            throw new DuplicateResourceException("You are already registered for this campaign");
        }

        CampaignRegistration reg = new CampaignRegistration();
        reg.setCampaign(campaign);
        reg.setDonor(donor);
        reg.setPreferredSlot(preferredSlot != null && !preferredSlot.isBlank() ? preferredSlot.trim() : "10:00-11:00");
        reg.setRegistrationStatus(RegistrationStatus.REGISTERED);
        reg = registrationRepository.save(reg);

        campaign.setRegisteredCount(campaign.getRegisteredCount() + 1);
        campaignRepository.save(campaign);

        notificationService.notifyUser(
                donor.getUser(),
                "Campaign Registration Confirmed: " + campaign.getTitle(),
                "You are registered for " + campaign.getTitle() + " at " + campaign.getVenueName() + " (" + reg.getPreferredSlot() + ").",
                NotificationType.CAMPAIGN,
                NotificationChannel.MULTI,
                "CAMPAIGN",
                campaign.getId()
        );

        return toRegDto(reg);
    }

    @Transactional(readOnly = true)
    public List<CampaignRegistrationDto> getMyRegistrations(Long userId) {
        DonorProfile donor = donorProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Donor profile not found"));
        return registrationRepository.findByDonorId(donor.getId()).stream().map(this::toRegDto).toList();
    }

    @Transactional(readOnly = true)
    public List<CampaignRegistrationDto> getCampaignRegistrations(CustomUserPrincipal principal, Long campaignId) {
        Campaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign not found"));
        ensureCanManageCampaign(principal, campaign);
        return registrationRepository.findByCampaignId(campaignId).stream().map(this::toRegDto).toList();
    }

    @Transactional
    public CampaignRegistrationDto updateRegistrationStatus(
            CustomUserPrincipal principal, Long campaignId, Long regId, RegistrationStatus status) {
        if (status == null) {
            throw new BusinessRuleException("Registration status is required");
        }
        Campaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign not found"));
        ensureCanManageCampaign(principal, campaign);

        CampaignRegistration reg = registrationRepository.findById(regId)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found"));
        if (!reg.getCampaign().getId().equals(campaignId)) {
            throw new BusinessRuleException("Registration does not belong to this campaign");
        }
        reg.setRegistrationStatus(status);
        if (status == RegistrationStatus.CHECKED_IN) {
            reg.setCheckedInAt(LocalDateTime.now());
        } else if (status == RegistrationStatus.DONATED) {
            campaign.setCollectedUnits(campaign.getCollectedUnits() + 1);
            campaignRepository.save(campaign);
        }
        return toRegDto(registrationRepository.save(reg));
    }

    private void ensureCanManageCampaign(CustomUserPrincipal principal, Campaign campaign) {
        if (principal.getRole() == UserRole.ADMIN) {
            return;
        }
        if (principal.getRole() == UserRole.HOSPITAL && campaign.getCreatedByUser().getId().equals(principal.getId())) {
            return;
        }
        throw new UnauthorizedAccessException("You do not have permission to manage this campaign");
    }

    private CampaignDto toDto(Campaign entity) {
        CampaignDto dto = new CampaignDto();
        dto.setId(entity.getId());
        dto.setCampaignCode(entity.getCampaignCode());
        if (entity.getOrganizerHospital() != null) {
            dto.setOrganizerHospitalId(entity.getOrganizerHospital().getId());
            dto.setOrganizerHospitalName(entity.getOrganizerHospital().getHospitalName());
        }
        dto.setTitle(entity.getTitle());
        dto.setDescription(entity.getDescription());
        dto.setVenueName(entity.getVenueName());
        dto.setAddressLine(entity.getAddressLine());
        dto.setCity(entity.getCity());
        dto.setState(entity.getState());
        dto.setLatitude(entity.getLatitude());
        dto.setLongitude(entity.getLongitude());
        dto.setStartDatetime(entity.getStartDatetime());
        dto.setEndDatetime(entity.getEndDatetime());
        dto.setTargetUnits(entity.getTargetUnits());
        dto.setRegisteredCount(entity.getRegisteredCount());
        dto.setCollectedUnits(entity.getCollectedUnits());
        dto.setStatus(entity.getStatus());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }

    private CampaignRegistrationDto toRegDto(CampaignRegistration reg) {
        CampaignRegistrationDto dto = new CampaignRegistrationDto();
        dto.setId(reg.getId());
        dto.setCampaignId(reg.getCampaign().getId());
        dto.setCampaignTitle(reg.getCampaign().getTitle());
        dto.setDonorId(reg.getDonor().getId());
        dto.setDonorCode(reg.getDonor().getDonorCode());
        dto.setDonorName(reg.getDonor().getUser().getFullName());
        dto.setDonorBloodGroup(reg.getDonor().getBloodGroup());
        dto.setPreferredSlot(reg.getPreferredSlot());
        dto.setRegistrationStatus(reg.getRegistrationStatus());
        dto.setRegisteredAt(reg.getRegisteredAt());
        dto.setCheckedInAt(reg.getCheckedInAt());
        return dto;
    }
}
