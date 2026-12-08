package com.hemoconnect.service;

import com.hemoconnect.certificate.CertificateService;
import com.hemoconnect.dto.common.PagedResponse;
import com.hemoconnect.dto.donation.DonationDto;
import com.hemoconnect.dto.donation.RecordDonationRequest;
import com.hemoconnect.entity.*;
import com.hemoconnect.entity.enums.*;
import com.hemoconnect.exception.BusinessRuleException;
import com.hemoconnect.exception.ResourceNotFoundException;
import com.hemoconnect.exception.UnauthorizedAccessException;
import com.hemoconnect.repository.*;
import com.hemoconnect.reward.RewardService;
import com.hemoconnect.util.CodeGeneratorUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class DonationService {

    private final DonationRepository donationRepository;
    private final DonorProfileRepository donorProfileRepository;
    private final HospitalProfileRepository hospitalProfileRepository;
    private final BloodRequestRepository bloodRequestRepository;
    private final DonorAppointmentRepository appointmentRepository;
    private final CampaignRepository campaignRepository;
    private final DonorMatchRepository donorMatchRepository;
    private final BloodInventoryRepository inventoryRepository;
    private final StockMovementRepository stockMovementRepository;
    private final CertificateRepository certificateRepository;
    private final CertificateService certificateService;
    private final RewardService rewardService;

    public DonationService(
            DonationRepository donationRepository,
            DonorProfileRepository donorProfileRepository,
            HospitalProfileRepository hospitalProfileRepository,
            BloodRequestRepository bloodRequestRepository,
            DonorAppointmentRepository appointmentRepository,
            CampaignRepository campaignRepository,
            DonorMatchRepository donorMatchRepository,
            BloodInventoryRepository inventoryRepository,
            StockMovementRepository stockMovementRepository,
            CertificateRepository certificateRepository,
            CertificateService certificateService,
            RewardService rewardService) {
        this.donationRepository = donationRepository;
        this.donorProfileRepository = donorProfileRepository;
        this.hospitalProfileRepository = hospitalProfileRepository;
        this.bloodRequestRepository = bloodRequestRepository;
        this.appointmentRepository = appointmentRepository;
        this.campaignRepository = campaignRepository;
        this.donorMatchRepository = donorMatchRepository;
        this.inventoryRepository = inventoryRepository;
        this.stockMovementRepository = stockMovementRepository;
        this.certificateRepository = certificateRepository;
        this.certificateService = certificateService;
        this.rewardService = rewardService;
    }

    @Transactional
    public DonationDto recordDonation(Long hospitalUserId, RecordDonationRequest req) {
        HospitalProfile hospital = hospitalProfileRepository.findByUserId(hospitalUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Hospital profile not found"));
        if (hospital.getVerificationStatus() != VerificationStatus.VERIFIED) {
            throw new UnauthorizedAccessException("Hospital must be verified to record donations");
        }

        DonorProfile donor = donorProfileRepository.findById(req.getDonorId())
                .orElseThrow(() -> new ResourceNotFoundException("Donor profile not found"));

        Donation donation = new Donation();
        donation.setDonationCode(CodeGeneratorUtil.generateCode("HC-DON"));
        donation.setDonor(donor);
        donation.setHospital(hospital);
        donation.setBloodGroup(donor.getBloodGroup());
        donation.setComponentType(req.getComponentType());
        donation.setUnitsDonated(req.getUnitsDonated());
        donation.setVolumeMl(req.getVolumeMl());
        donation.setDonationDate(req.getDonationDate());
        donation.setHemoglobinGDl(req.getHemoglobinGDl());
        donation.setScreeningClearedBy(req.getScreeningClearedBy().trim());
        donation.setRemarks(req.getRemarks());
        donation.setStatus(req.isClearImmediately() ? DonationStatus.CLEARED : DonationStatus.TESTING_QUARANTINE);

        if (req.getRequestId() != null) {
            BloodRequest bloodRequest = bloodRequestRepository.findById(req.getRequestId())
                    .orElseThrow(() -> new ResourceNotFoundException("Blood request not found"));
            if (!bloodRequest.getHospital().getId().equals(hospital.getId())) {
                throw new UnauthorizedAccessException("Blood request belongs to another hospital");
            }
            donation.setRequest(bloodRequest);
            donorMatchRepository.findByRequestIdAndDonorId(bloodRequest.getId(), donor.getId())
                    .ifPresent(match -> {
                        match.setMatchStatus(MatchStatus.COMPLETED);
                        donorMatchRepository.save(match);
                    });
        }
        if (req.getAppointmentId() != null) {
            DonorAppointment appt = appointmentRepository.findById(req.getAppointmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
            if (!appt.getHospital().getId().equals(hospital.getId()) || !appt.getDonor().getId().equals(donor.getId())) {
                throw new UnauthorizedAccessException("Appointment does not match this hospital and donor");
            }
            appt.setStatus(AppointmentStatus.COMPLETED);
            appointmentRepository.save(appt);
            donation.setAppointment(appt);
        }
        if (req.getCampaignId() != null) {
            Campaign campaign = campaignRepository.findById(req.getCampaignId())
                    .orElseThrow(() -> new ResourceNotFoundException("Campaign not found"));
            if (campaign.getOrganizerHospital() != null && !campaign.getOrganizerHospital().getId().equals(hospital.getId())) {
                throw new UnauthorizedAccessException("Campaign is organized by another hospital");
            }
            campaign.setCollectedUnits(campaign.getCollectedUnits() + req.getUnitsDonated());
            campaignRepository.save(campaign);
            donation.setCampaign(campaign);
        }

        donation = donationRepository.save(donation);

        // Update donor profile donation gap and count
        donor.setLastDonationDate(req.getDonationDate());
        LocalDate nextEligible = req.getDonationDate().plusDays(donor.getConfiguredGapDays());
        donor.setNextEligibleDate(nextEligible);
        donor.setTotalDonations(donor.getTotalDonations() + 1);
        donor.setScreeningStatus(ScreeningStatus.TEMPORARILY_DEFERRED);
        donor.setDeferralReason("Post-donation recovery period (" + donor.getConfiguredGapDays() + "-day prototype gap)");
        donor.setDeferralUntilDate(nextEligible);
        donorProfileRepository.save(donor);

        if (req.isAutoCreateQuarantineBatch()) {
            createLinkedInventoryBatch(donation, hospital, req.isClearImmediately());
        }

        if (donation.getStatus() == DonationStatus.CLEARED) {
            certificateService.issueCertificateForDonation(donation);
            rewardService.awardForClearedDonation(donation);
        }

        return toDto(donation);
    }

    @Transactional
    public DonationDto clearDonation(Long hospitalUserId, Long donationId) {
        HospitalProfile hospital = hospitalProfileRepository.findByUserId(hospitalUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Hospital profile not found"));
        Donation donation = donationRepository.findById(donationId)
                .orElseThrow(() -> new ResourceNotFoundException("Donation record not found"));

        if (!donation.getHospital().getId().equals(hospital.getId())) {
            throw new UnauthorizedAccessException("Cannot clear another hospital's donation record");
        }
        if (donation.getStatus() == DonationStatus.CLEARED) {
            throw new BusinessRuleException("Donation is already cleared");
        }
        if (donation.getStatus() == DonationStatus.DISCARDED) {
            throw new BusinessRuleException("Discarded donation cannot be cleared");
        }

        donation.setStatus(DonationStatus.CLEARED);
        donation = donationRepository.save(donation);

        certificateService.issueCertificateForDonation(donation);
        rewardService.awardForClearedDonation(donation);

        return toDto(donation);
    }

    @Transactional(readOnly = true)
    public PagedResponse<DonationDto> getMyDonations(Long userId, Pageable pageable) {
        DonorProfile donor = donorProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Donor profile not found"));
        Page<Donation> page = donationRepository.findByDonorIdOrderByDonationDateDesc(donor.getId(), pageable);
        return PagedResponse.from(page.map(this::toDto));
    }

    @Transactional(readOnly = true)
    public PagedResponse<DonationDto> getHospitalDonations(Long userId, Pageable pageable) {
        HospitalProfile hospital = hospitalProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Hospital profile not found"));
        Page<Donation> page = donationRepository.findByHospitalIdOrderByDonationDateDesc(hospital.getId(), pageable);
        return PagedResponse.from(page.map(this::toDto));
    }

    private void createLinkedInventoryBatch(Donation donation, HospitalProfile hospital, boolean cleared) {
        LocalDate expiry = switch (donation.getComponentType()) {
            case PLATELETS -> donation.getDonationDate().plusDays(5);
            case WHOLE_BLOOD -> donation.getDonationDate().plusDays(35);
            case PRBC -> donation.getDonationDate().plusDays(42);
            case PLASMA, CRYOPRECIPITATE -> donation.getDonationDate().plusDays(365);
        };

        BloodInventory inv = new BloodInventory();
        inv.setHospital(hospital);
        inv.setSourceDonation(donation);
        inv.setBatchNumber(CodeGeneratorUtil.generateCode("BCH"));
        inv.setBagCode(CodeGeneratorUtil.generateCode("BAG"));
        inv.setBloodGroup(donation.getBloodGroup());
        inv.setComponentType(donation.getComponentType());
        inv.setUnitsInitial(donation.getUnitsDonated());
        inv.setUnitsAvailable(donation.getUnitsDonated());
        inv.setVolumeMl(donation.getVolumeMl());
        inv.setCollectionDate(donation.getDonationDate());
        inv.setExpiryDate(expiry);
        inv.setStatus(cleared ? InventoryStatus.AVAILABLE : InventoryStatus.QUARANTINE);
        inv.setTestingStatus(cleared ? TestingStatus.PASSED : TestingStatus.PENDING);
        inv.setQuarantineReason(cleared ? null : "Post-collection TTI/NAT screening pending");
        inv = inventoryRepository.save(inv);

        StockMovement sm = new StockMovement();
        sm.setInventory(inv);
        sm.setHospital(hospital);
        sm.setPerformedByUser(hospital.getUser());
        sm.setMovementType(cleared ? MovementType.STOCK_IN : MovementType.QUARANTINE_HOLD);
        sm.setUnitsChanged(inv.getUnitsAvailable());
        sm.setBalanceAfter(inv.getUnitsAvailable());
        sm.setReason("Created from donation " + donation.getDonationCode());
        stockMovementRepository.save(sm);
    }

    private DonationDto toDto(Donation d) {
        DonationDto dto = new DonationDto();
        dto.setId(d.getId());
        dto.setDonationCode(d.getDonationCode());
        dto.setDonorId(d.getDonor().getId());
        dto.setDonorCode(d.getDonor().getDonorCode());
        dto.setDonorName(d.getDonor().getUser().getFullName());
        dto.setHospitalId(d.getHospital().getId());
        dto.setHospitalName(d.getHospital().getHospitalName());
        dto.setRequestId(d.getRequest() != null ? d.getRequest().getId() : null);
        dto.setAppointmentId(d.getAppointment() != null ? d.getAppointment().getId() : null);
        dto.setCampaignId(d.getCampaign() != null ? d.getCampaign().getId() : null);
        dto.setBloodGroup(d.getBloodGroup());
        dto.setComponentType(d.getComponentType());
        dto.setUnitsDonated(d.getUnitsDonated());
        dto.setVolumeMl(d.getVolumeMl());
        dto.setDonationDate(d.getDonationDate());
        dto.setHemoglobinGDl(d.getHemoglobinGDl());
        dto.setScreeningClearedBy(d.getScreeningClearedBy());
        dto.setStatus(d.getStatus());
        dto.setRemarks(d.getRemarks());
        certificateRepository.findByDonationId(d.getId())
                .ifPresent(cert -> dto.setCertificateNumber(cert.getCertificateNumber()));
        dto.setCreatedAt(d.getCreatedAt());
        return dto;
    }
}
