package com.hemoconnect.inventory;

import com.hemoconnect.entity.enums.BloodGroup;
import com.hemoconnect.entity.enums.ComponentType;
import com.hemoconnect.entity.enums.TestingStatus;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CreateInventoryBatchRequest {

    @NotBlank(message = "Batch number is required")
    @Size(max = 60)
    private String batchNumber;

    @NotBlank(message = "Bag code is required")
    @Size(max = 60)
    private String bagCode;

    @NotNull(message = "Blood group is required")
    private BloodGroup bloodGroup;

    @NotNull(message = "Component type is required")
    private ComponentType componentType;

    @Min(1) @Max(50)
    private int unitsInitial = 1;

    @Min(100) @Max(600)
    private int volumeMl = 350;

    @NotNull(message = "Collection date is required")
    private LocalDate collectionDate;

    @NotNull(message = "Expiry date is required")
    private LocalDate expiryDate;

    private BigDecimal storageTemperatureC;

    @Size(max = 50)
    private String storageUnitCode;

    private TestingStatus testingStatus = TestingStatus.PENDING;

    @Size(max = 255)
    private String quarantineReason;

    private String releasedBy;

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
    public int getVolumeMl() { return volumeMl; }
    public void setVolumeMl(int volumeMl) { this.volumeMl = volumeMl; }
    public LocalDate getCollectionDate() { return collectionDate; }
    public void setCollectionDate(LocalDate collectionDate) { this.collectionDate = collectionDate; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
    public BigDecimal getStorageTemperatureC() { return storageTemperatureC; }
    public void setStorageTemperatureC(BigDecimal storageTemperatureC) { this.storageTemperatureC = storageTemperatureC; }
    public String getStorageUnitCode() { return storageUnitCode; }
    public void setStorageUnitCode(String storageUnitCode) { this.storageUnitCode = storageUnitCode; }
    public TestingStatus getTestingStatus() { return testingStatus; }
    public void setTestingStatus(TestingStatus testingStatus) { this.testingStatus = testingStatus; }
    public String getQuarantineReason() { return quarantineReason; }
    public void setQuarantineReason(String quarantineReason) { this.quarantineReason = quarantineReason; }
    public String getReleasedBy() { return releasedBy; }
    public void setReleasedBy(String releasedBy) { this.releasedBy = releasedBy; }
}
