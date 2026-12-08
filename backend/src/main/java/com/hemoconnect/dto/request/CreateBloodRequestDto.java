package com.hemoconnect.dto.request;

import com.hemoconnect.entity.enums.BloodGroup;
import com.hemoconnect.entity.enums.ComponentType;
import com.hemoconnect.entity.enums.UrgencyLevel;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public class CreateBloodRequestDto {

    @NotNull(message = "Blood group is required")
    private BloodGroup bloodGroup;

    @NotNull(message = "Blood component type is required")
    private ComponentType componentType;

    @Min(value = 1, message = "At least 1 unit is required")
    @Max(value = 50, message = "Maximum 50 units per single request")
    private int unitsRequired;

    @NotNull(message = "Urgency level is required")
    private UrgencyLevel urgencyLevel;

    @Min(5) @Max(100)
    private Integer searchRadiusKm = 10;

    @Size(max = 60)
    private String patientReferenceCode;

    @Size(max = 255)
    private String clinicalIndication;

    @NotNull(message = "Required-by timestamp is required")
    @Future(message = "Required-by timestamp must be in the future")
    private LocalDateTime requiredBy;

    public BloodGroup getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(BloodGroup bloodGroup) { this.bloodGroup = bloodGroup; }
    public ComponentType getComponentType() { return componentType; }
    public void setComponentType(ComponentType componentType) { this.componentType = componentType; }
    public int getUnitsRequired() { return unitsRequired; }
    public void setUnitsRequired(int unitsRequired) { this.unitsRequired = unitsRequired; }
    public UrgencyLevel getUrgencyLevel() { return urgencyLevel; }
    public void setUrgencyLevel(UrgencyLevel urgencyLevel) { this.urgencyLevel = urgencyLevel; }
    public Integer getSearchRadiusKm() { return searchRadiusKm; }
    public void setSearchRadiusKm(Integer searchRadiusKm) { this.searchRadiusKm = searchRadiusKm; }
    public String getPatientReferenceCode() { return patientReferenceCode; }
    public void setPatientReferenceCode(String patientReferenceCode) { this.patientReferenceCode = patientReferenceCode; }
    public String getClinicalIndication() { return clinicalIndication; }
    public void setClinicalIndication(String clinicalIndication) { this.clinicalIndication = clinicalIndication; }
    public LocalDateTime getRequiredBy() { return requiredBy; }
    public void setRequiredBy(LocalDateTime requiredBy) { this.requiredBy = requiredBy; }
}
