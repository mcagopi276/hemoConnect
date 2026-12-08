package com.hemoconnect.inventory;

import com.hemoconnect.entity.enums.BloodGroup;
import com.hemoconnect.entity.enums.ComponentType;
import com.hemoconnect.entity.enums.InventoryStatus;
import com.hemoconnect.entity.enums.TestingStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class BloodInventoryDto {
    private Long id;
    private Long hospitalId;
    private String hospitalName;
    private Long sourceDonationId;
    private String batchNumber;
    private String bagCode;
    private BloodGroup bloodGroup;
    private ComponentType componentType;
    private int unitsInitial;
    private int unitsAvailable;
    private int volumeMl;
    private LocalDate collectionDate;
    private LocalDate expiryDate;
    private boolean expiringSoon;
    private BigDecimal storageTemperatureC;
    private String storageUnitCode;
    private InventoryStatus status;
    private TestingStatus testingStatus;
    private String quarantineReason;
    private String releasedBy;
    private LocalDateTime releasedAt;
    private Instant createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getHospitalId() { return hospitalId; }
    public void setHospitalId(Long hospitalId) { this.hospitalId = hospitalId; }
    public String getHospitalName() { return hospitalName; }
    public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; }
    public Long getSourceDonationId() { return sourceDonationId; }
    public void setSourceDonationId(Long sourceDonationId) { this.sourceDonationId = sourceDonationId; }
    public String getBatchNumber() { return batchNumber; }
    public void setBatchNumber(String batchNumber) { this.batchNumber = batchNumber; }
    public String getBagCode() { return bagCode; }
    public void setBagCode(String bagCode) { this.bagCode = bagCode; }
    public BloodGroup getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(BloodGroup bloodGroup) { this.bloodGroup = bloodGroup; }
    public ComponentType getComponentType() { return componentType; }
    public void setComponentType(ComponentType componentType) { this.componentType = componentType; }
    public int getUnitsInitial() { return unitsInitial; }
    public void setUnitsInitial(int unitsInitial) { this.unitsInitial = unitsInitial; }
    public int getUnitsAvailable() { return unitsAvailable; }
    public void setUnitsAvailable(int unitsAvailable) { this.unitsAvailable = unitsAvailable; }
    public int getVolumeMl() { return volumeMl; }
    public void setVolumeMl(int volumeMl) { this.volumeMl = volumeMl; }
    public LocalDate getCollectionDate() { return collectionDate; }
    public void setCollectionDate(LocalDate collectionDate) { this.collectionDate = collectionDate; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
    public boolean isExpiringSoon() { return expiringSoon; }
    public void setExpiringSoon(boolean expiringSoon) { this.expiringSoon = expiringSoon; }
    public BigDecimal getStorageTemperatureC() { return storageTemperatureC; }
    public void setStorageTemperatureC(BigDecimal storageTemperatureC) { this.storageTemperatureC = storageTemperatureC; }
    public String getStorageUnitCode() { return storageUnitCode; }
    public void setStorageUnitCode(String storageUnitCode) { this.storageUnitCode = storageUnitCode; }
    public InventoryStatus getStatus() { return status; }
    public void setStatus(InventoryStatus status) { this.status = status; }
    public TestingStatus getTestingStatus() { return testingStatus; }
    public void setTestingStatus(TestingStatus testingStatus) { this.testingStatus = testingStatus; }
    public String getQuarantineReason() { return quarantineReason; }
    public void setQuarantineReason(String quarantineReason) { this.quarantineReason = quarantineReason; }
    public String getReleasedBy() { return releasedBy; }
    public void setReleasedBy(String releasedBy) { this.releasedBy = releasedBy; }
    public LocalDateTime getReleasedAt() { return releasedAt; }
    public void setReleasedAt(LocalDateTime releasedAt) { this.releasedAt = releasedAt; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
