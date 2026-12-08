package com.hemoconnect.inventory;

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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class InventoryService {

    private static final Logger log = LoggerFactory.getLogger(InventoryService.class);

    private final BloodInventoryRepository inventoryRepository;
    private final StockMovementRepository movementRepository;
    private final HospitalProfileRepository hospitalProfileRepository;
    private final BloodRequestRepository bloodRequestRepository;
    private final NotificationService notificationService;

    public InventoryService(
            BloodInventoryRepository inventoryRepository,
            StockMovementRepository movementRepository,
            HospitalProfileRepository hospitalProfileRepository,
            BloodRequestRepository bloodRequestRepository,
            NotificationService notificationService) {
        this.inventoryRepository = inventoryRepository;
        this.movementRepository = movementRepository;
        this.hospitalProfileRepository = hospitalProfileRepository;
        this.bloodRequestRepository = bloodRequestRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public BloodInventoryDto addBatch(Long userId, CreateInventoryBatchRequest req) {
        HospitalProfile hospital = requireVerifiedHospital(userId);
        if (req.getExpiryDate().isBefore(req.getCollectionDate())) {
            throw new BusinessRuleException("Expiry date cannot be earlier than collection date");
        }
        if (req.getExpiryDate().isBefore(LocalDate.now())) {
            throw new BusinessRuleException("Cannot add an already expired blood batch");
        }
        if (inventoryRepository.findByBagCode(req.getBagCode().trim()).isPresent()) {
            throw new DuplicateResourceException("A blood bag with code " + req.getBagCode() + " already exists");
        }

        BloodInventory inv = new BloodInventory();
        inv.setHospital(hospital);
        inv.setBatchNumber(req.getBatchNumber().trim());
        inv.setBagCode(req.getBagCode().trim());
        inv.setBloodGroup(req.getBloodGroup());
        inv.setComponentType(req.getComponentType());
        inv.setUnitsInitial(req.getUnitsInitial());
        inv.setUnitsAvailable(req.getUnitsInitial());
        inv.setVolumeMl(req.getVolumeMl());
        inv.setCollectionDate(req.getCollectionDate());
        inv.setExpiryDate(req.getExpiryDate());
        inv.setStorageTemperatureC(req.getStorageTemperatureC());
        inv.setStorageUnitCode(req.getStorageUnitCode());

        if (req.getTestingStatus() == TestingStatus.PASSED && req.getReleasedBy() != null && !req.getReleasedBy().isBlank()) {
            inv.setTestingStatus(TestingStatus.PASSED);
            inv.setStatus(InventoryStatus.AVAILABLE);
            inv.setReleasedBy(req.getReleasedBy().trim());
            inv.setReleasedAt(LocalDateTime.now());
        } else {
            inv.setTestingStatus(TestingStatus.PENDING);
            inv.setStatus(InventoryStatus.QUARANTINE);
            inv.setQuarantineReason(req.getQuarantineReason() != null
                    ? req.getQuarantineReason()
                    : "Pending routine TTI/NAT serology clearance");
        }

        inv = inventoryRepository.save(inv);

        recordMovement(
                inv,
                hospital,
                null,
                hospital.getUser(),
                inv.getStatus() == InventoryStatus.AVAILABLE ? MovementType.STOCK_IN : MovementType.QUARANTINE_HOLD,
                inv.getUnitsAvailable(),
                inv.getUnitsAvailable(),
                inv.getStatus() == InventoryStatus.AVAILABLE ? "Cleared batch added to inventory" : inv.getQuarantineReason()
        );

        return toDto(inv);
    }

    @Transactional
    public BloodInventoryDto updateQuarantineStatus(Long userId, Long inventoryId, QuarantineReleaseRequest req) {
        HospitalProfile hospital = requireVerifiedHospital(userId);
        BloodInventory inv = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory batch not found"));

        if (!inv.getHospital().getId().equals(hospital.getId())) {
            throw new UnauthorizedAccessException("Cannot modify another hospital's inventory batch");
        }
        if (inv.getStatus() == InventoryStatus.EXPIRED || inv.getStatus() == InventoryStatus.ISSUED) {
            throw new BusinessRuleException("Cannot update quarantine status for expired or issued batch");
        }

        inv.setTestingStatus(req.getTestingStatus());
        if (req.getTestingStatus() == TestingStatus.PASSED) {
            if (inv.getExpiryDate().isBefore(LocalDate.now())) {
                throw new BusinessRuleException("Batch is expired and cannot be released to AVAILABLE stock");
            }
            inv.setStatus(InventoryStatus.AVAILABLE);
            inv.setReleasedBy(req.getReviewedBy().trim());
            inv.setReleasedAt(LocalDateTime.now());
            inv.setQuarantineReason(null);
            recordMovement(inv, hospital, null, hospital.getUser(), MovementType.QUARANTINE_RELEASE,
                    0, inv.getUnitsAvailable(), "Cleared by " + req.getReviewedBy());
        } else if (req.getTestingStatus() == TestingStatus.REACTIVE_HOLD) {
            int discardedUnits = inv.getUnitsAvailable();
            inv.setStatus(InventoryStatus.DISCARDED);
            inv.setUnitsAvailable(0);
            inv.setQuarantineReason(req.getRemarks() != null ? req.getRemarks() : "Reactive TTI hold - discarded per protocol");
            recordMovement(inv, hospital, null, hospital.getUser(), MovementType.DISCARD,
                    -discardedUnits, 0, inv.getQuarantineReason());
        } else {
            inv.setStatus(InventoryStatus.QUARANTINE);
            inv.setQuarantineReason(req.getRemarks());
        }

        return toDto(inventoryRepository.save(inv));
    }

    @Transactional
    public BloodInventoryDto issueStock(Long userId, Long inventoryId, StockIssueRequest req) {
        HospitalProfile hospital = requireVerifiedHospital(userId);
        BloodInventory inv = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory batch not found"));

        if (!inv.getHospital().getId().equals(hospital.getId())) {
            throw new UnauthorizedAccessException("Cannot issue stock from another hospital");
        }
        if (inv.getStatus() != InventoryStatus.AVAILABLE && inv.getStatus() != InventoryStatus.RESERVED) {
            throw new BusinessRuleException("Only AVAILABLE or RESERVED batches can be issued (current: " + inv.getStatus() + ")");
        }
        if (inv.getExpiryDate().isBefore(LocalDate.now())) {
            inv.setStatus(InventoryStatus.EXPIRED);
            inventoryRepository.save(inv);
            throw new BusinessRuleException("Cannot issue expired blood batch " + inv.getBatchNumber());
        }
        if (inv.getUnitsAvailable() < req.getUnitsToIssue()) {
            throw new BusinessRuleException("Insufficient available units in batch (available: " + inv.getUnitsAvailable() + ")");
        }

        BloodRequest linkedRequest = null;
        if (req.getRequestId() != null) {
            linkedRequest = bloodRequestRepository.findById(req.getRequestId())
                    .orElseThrow(() -> new ResourceNotFoundException("Linked blood request not found"));
            if (!linkedRequest.getHospital().getId().equals(hospital.getId())) {
                throw new UnauthorizedAccessException("Cannot fulfill another hospital's blood request from your inventory");
            }
        }

        inv.setUnitsAvailable(inv.getUnitsAvailable() - req.getUnitsToIssue());
        if (inv.getUnitsAvailable() == 0) {
            inv.setStatus(InventoryStatus.ISSUED);
        }
        inv = inventoryRepository.save(inv);

        recordMovement(
                inv,
                hospital,
                linkedRequest,
                hospital.getUser(),
                MovementType.ISSUE_OUT,
                -req.getUnitsToIssue(),
                inv.getUnitsAvailable(),
                req.getReason() != null ? req.getReason() : "Issued for clinical transfusion"
        );

        if (linkedRequest != null) {
            int newFulfilled = Math.min(linkedRequest.getUnitsRequired(), linkedRequest.getUnitsFulfilled() + req.getUnitsToIssue());
            linkedRequest.setUnitsFulfilled(newFulfilled);
            if (newFulfilled >= linkedRequest.getUnitsRequired()) {
                linkedRequest.setStatus(RequestStatus.FULFILLED);
                linkedRequest.setFulfilledAt(LocalDateTime.now());
            } else {
                linkedRequest.setStatus(RequestStatus.PARTIALLY_FULFILLED);
            }
            bloodRequestRepository.save(linkedRequest);
        }

        // Check low-stock threshold after issuing
        int remaining = inventoryRepository.sumAvailableUnits(hospital.getId(), inv.getBloodGroup(), inv.getComponentType());
        if (remaining < hospital.getLowStockThresholdUnits()) {
            notificationService.notifyUser(
                    hospital.getUser(),
                    String.format("Low Stock Alert: %s %s (%d unit(s) left)",
                            inv.getBloodGroup().getLabel(), inv.getComponentType().name(), remaining),
                    String.format("Available %s %s stock is %d unit(s), below your threshold of %d.",
                            inv.getBloodGroup().getLabel(), inv.getComponentType().name(),
                            remaining, hospital.getLowStockThresholdUnits()),
                    NotificationType.LOW_STOCK,
                    NotificationChannel.MULTI,
                    "BLOOD_INVENTORY",
                    inv.getId()
            );
        }

        return toDto(inv);
    }

    @Transactional(readOnly = true)
    public PagedResponse<BloodInventoryDto> getInventory(
            CustomUserPrincipal principal,
            InventoryStatus status,
            Long hospitalIdParam,
            Pageable pageable) {

        Page<BloodInventory> page;
        if (principal.getRole() == UserRole.HOSPITAL) {
            HospitalProfile hp = hospitalProfileRepository.findByUserId(principal.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Hospital profile not found"));
            page = (status != null)
                    ? inventoryRepository.findByHospitalIdAndStatus(hp.getId(), status, pageable)
                    : inventoryRepository.findByHospitalId(hp.getId(), pageable);
        } else if (hospitalIdParam != null) {
            page = (status != null)
                    ? inventoryRepository.findByHospitalIdAndStatus(hospitalIdParam, status, pageable)
                    : inventoryRepository.findByHospitalId(hospitalIdParam, pageable);
        } else {
            page = inventoryRepository.findAll(pageable);
        }
        return PagedResponse.from(page.map(this::toDto));
    }

    @Transactional(readOnly = true)
    public List<BloodInventoryDto> getExpiringSoon(Long userId, int days) {
        HospitalProfile hp = hospitalProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Hospital profile not found"));
        LocalDate cutoff = LocalDate.now().plusDays(Math.max(1, days));
        return inventoryRepository.findByStatusAndExpiryDateLessThanEqual(InventoryStatus.AVAILABLE, cutoff)
                .stream()
                .filter(b -> b.getHospital().getId().equals(hp.getId()))
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public PagedResponse<StockMovementDto> getStockMovements(CustomUserPrincipal principal, Long hospitalIdParam, Pageable pageable) {
        Long targetHospitalId = hospitalIdParam;
        if (principal.getRole() == UserRole.HOSPITAL) {
            targetHospitalId = hospitalProfileRepository.findByUserId(principal.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Hospital profile not found"))
                    .getId();
        }
        Page<StockMovement> page = (targetHospitalId != null)
                ? movementRepository.findByHospitalIdOrderByCreatedAtDesc(targetHospitalId, pageable)
                : movementRepository.findAll(pageable);
        return PagedResponse.from(page.map(this::toMovementDto));
    }

    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public int runExpirySweep() {
        LocalDate today = LocalDate.now();
        List<BloodInventory> expired = new java.util.ArrayList<>();
        LocalDate yesterday = today.minusDays(1);
        expired.addAll(inventoryRepository.findByStatusAndExpiryDateLessThanEqual(InventoryStatus.AVAILABLE, yesterday));
        expired.addAll(inventoryRepository.findByStatusAndExpiryDateLessThanEqual(InventoryStatus.QUARANTINE, yesterday));
        expired.addAll(inventoryRepository.findByStatusAndExpiryDateLessThanEqual(InventoryStatus.RESERVED, yesterday));
        int count = 0;
        for (BloodInventory inv : expired) {
            int lost = inv.getUnitsAvailable();
            inv.setStatus(InventoryStatus.EXPIRED);
            inv.setUnitsAvailable(0);
            inventoryRepository.save(inv);
            recordMovement(inv, inv.getHospital(), null, null, MovementType.EXPIRED_WRITE_OFF,
                    -lost, 0, "Automated expiry write-off on " + today);
            notificationService.notifyUser(
                    inv.getHospital().getUser(),
                    "Batch Expired: " + inv.getBatchNumber(),
                    String.format("Batch %s (%s %s) expired on %s and was written off.",
                            inv.getBatchNumber(), inv.getBloodGroup().getLabel(), inv.getComponentType().name(), inv.getExpiryDate()),
                    NotificationType.EXPIRY_ALERT,
                    NotificationChannel.IN_APP,
                    "BLOOD_INVENTORY",
                    inv.getId()
            );
            count++;
        }
        if (count > 0) {
            log.info("Expiry sweep marked {} expired blood inventory batch(es)", count);
        }
        return count;
    }

    private void recordMovement(
            BloodInventory inv,
            HospitalProfile hospital,
            BloodRequest request,
            User actor,
            MovementType type,
            int unitsChanged,
            int balanceAfter,
            String reason) {
        StockMovement movement = new StockMovement();
        movement.setInventory(inv);
        movement.setHospital(hospital);
        movement.setRequest(request);
        movement.setPerformedByUser(actor);
        movement.setMovementType(type);
        movement.setUnitsChanged(unitsChanged);
        movement.setBalanceAfter(balanceAfter);
        movement.setReason(reason);
        movementRepository.save(movement);
    }

    private HospitalProfile requireVerifiedHospital(Long userId) {
        HospitalProfile hp = hospitalProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Hospital profile not found"));
        if (hp.getVerificationStatus() != VerificationStatus.VERIFIED) {
            throw new UnauthorizedAccessException("Hospital must be verified before managing blood inventory");
        }
        return hp;
    }

    private BloodInventoryDto toDto(BloodInventory inv) {
        BloodInventoryDto dto = new BloodInventoryDto();
        dto.setId(inv.getId());
        dto.setHospitalId(inv.getHospital().getId());
        dto.setHospitalName(inv.getHospital().getHospitalName());
        dto.setSourceDonationId(inv.getSourceDonation() != null ? inv.getSourceDonation().getId() : null);
        dto.setBatchNumber(inv.getBatchNumber());
        dto.setBagCode(inv.getBagCode());
        dto.setBloodGroup(inv.getBloodGroup());
        dto.setComponentType(inv.getComponentType());
        dto.setUnitsInitial(inv.getUnitsInitial());
        dto.setUnitsAvailable(inv.getUnitsAvailable());
        dto.setVolumeMl(inv.getVolumeMl());
        dto.setCollectionDate(inv.getCollectionDate());
        dto.setExpiryDate(inv.getExpiryDate());
        dto.setExpiringSoon(inv.getStatus() == InventoryStatus.AVAILABLE
                && !inv.getExpiryDate().isAfter(LocalDate.now().plusDays(3)));
        dto.setStorageTemperatureC(inv.getStorageTemperatureC());
        dto.setStorageUnitCode(inv.getStorageUnitCode());
        dto.setStatus(inv.getStatus());
        dto.setTestingStatus(inv.getTestingStatus());
        dto.setQuarantineReason(inv.getQuarantineReason());
        dto.setReleasedBy(inv.getReleasedBy());
        dto.setReleasedAt(inv.getReleasedAt());
        dto.setCreatedAt(inv.getCreatedAt());
        return dto;
    }

    private StockMovementDto toMovementDto(StockMovement sm) {
        StockMovementDto dto = new StockMovementDto();
        dto.setId(sm.getId());
        dto.setInventoryId(sm.getInventory().getId());
        dto.setBatchNumber(sm.getInventory().getBatchNumber());
        dto.setBagCode(sm.getInventory().getBagCode());
        dto.setBloodGroup(sm.getInventory().getBloodGroup());
        dto.setComponentType(sm.getInventory().getComponentType());
        dto.setRequestId(sm.getRequest() != null ? sm.getRequest().getId() : null);
        dto.setMovementType(sm.getMovementType());
        dto.setUnitsChanged(sm.getUnitsChanged());
        dto.setBalanceAfter(sm.getBalanceAfter());
        dto.setReason(sm.getReason());
        dto.setCreatedAt(sm.getCreatedAt());
        return dto;
    }
}
