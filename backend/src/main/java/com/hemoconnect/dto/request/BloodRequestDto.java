package com.hemoconnect.dto.request;

import com.hemoconnect.entity.enums.BloodGroup;
import com.hemoconnect.entity.enums.ComponentType;
import com.hemoconnect.entity.enums.RequestStatus;
import com.hemoconnect.entity.enums.UrgencyLevel;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

public class BloodRequestDto {
    private Long id;
    private String requestCode;
    private Long hospitalId;
    private String hospitalName;
    private String hospitalCity;
    private BigDecimal hospitalLatitude;
    private BigDecimal hospitalLongitude;
    private BloodGroup bloodGroup;
    private ComponentType componentType;
    private int unitsRequired;
    private int unitsFulfilled;
    private UrgencyLevel urgencyLevel;
    private int searchRadiusKm;
    private int escalationLevel;
    private LocalDateTime escalatedAt;
    private RequestStatus status;
    private String patientReferenceCode;
    private String clinicalIndication;
    private LocalDateTime requiredBy;
    private LocalDateTime responseDeadline;
    private LocalDateTime fulfilledAt;
    private Instant createdAt;
    private long matchedDonorsCount;
    private long acceptedDonorsCount;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRequestCode() { return requestCode; }
    public void setRequestCode(String requestCode) { this.requestCode = requestCode; }
    public Long getHospitalId() { return hospitalId; }
    public void setHospitalId(Long hospitalId) { this.hospitalId = hospitalId; }
    public String getHospitalName() { return hospitalName; }
    public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; }
    public String getHospitalCity() { return hospitalCity; }
    public void setHospitalCity(String hospitalCity) { this.hospitalCity = hospitalCity; }
    public BigDecimal getHospitalLatitude() { return hospitalLatitude; }
    public void setHospitalLatitude(BigDecimal hospitalLatitude) { this.hospitalLatitude = hospitalLatitude; }
    public BigDecimal getHospitalLongitude() { return hospitalLongitude; }
    public void setHospitalLongitude(BigDecimal hospitalLongitude) { this.hospitalLongitude = hospitalLongitude; }
    public BloodGroup getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(BloodGroup bloodGroup) { this.bloodGroup = bloodGroup; }
    public ComponentType getComponentType() { return componentType; }
    public void setComponentType(ComponentType componentType) { this.componentType = componentType; }
    public int getUnitsRequired() { return unitsRequired; }
    public void setUnitsRequired(int unitsRequired) { this.unitsRequired = unitsRequired; }
    public int getUnitsFulfilled() { return unitsFulfilled; }
    public void setUnitsFulfilled(int unitsFulfilled) { this.unitsFulfilled = unitsFulfilled; }
    public UrgencyLevel getUrgencyLevel() { return urgencyLevel; }
    public void setUrgencyLevel(UrgencyLevel urgencyLevel) { this.urgencyLevel = urgencyLevel; }
    public int getSearchRadiusKm() { return searchRadiusKm; }
    public void setSearchRadiusKm(int searchRadiusKm) { this.searchRadiusKm = searchRadiusKm; }
    public int getEscalationLevel() { return escalationLevel; }
    public void setEscalationLevel(int escalationLevel) { this.escalationLevel = escalationLevel; }
    public LocalDateTime getEscalatedAt() { return escalatedAt; }
    public void setEscalatedAt(LocalDateTime escalatedAt) { this.escalatedAt = escalatedAt; }
    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }
    public String getPatientReferenceCode() { return patientReferenceCode; }
    public void setPatientReferenceCode(String patientReferenceCode) { this.patientReferenceCode = patientReferenceCode; }
    public String getClinicalIndication() { return clinicalIndication; }
    public void setClinicalIndication(String clinicalIndication) { this.clinicalIndication = clinicalIndication; }
    public LocalDateTime getRequiredBy() { return requiredBy; }
    public void setRequiredBy(LocalDateTime requiredBy) { this.requiredBy = requiredBy; }
    public LocalDateTime getResponseDeadline() { return responseDeadline; }
    public void setResponseDeadline(LocalDateTime responseDeadline) { this.responseDeadline = responseDeadline; }
    public LocalDateTime getFulfilledAt() { return fulfilledAt; }
    public void setFulfilledAt(LocalDateTime fulfilledAt) { this.fulfilledAt = fulfilledAt; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public long getMatchedDonorsCount() { return matchedDonorsCount; }
    public void setMatchedDonorsCount(long matchedDonorsCount) { this.matchedDonorsCount = matchedDonorsCount; }
    public long getAcceptedDonorsCount() { return acceptedDonorsCount; }
    public void setAcceptedDonorsCount(long acceptedDonorsCount) { this.acceptedDonorsCount = acceptedDonorsCount; }
}
