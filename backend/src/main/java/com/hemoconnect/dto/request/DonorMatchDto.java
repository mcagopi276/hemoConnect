package com.hemoconnect.dto.request;

import com.hemoconnect.entity.enums.BloodGroup;
import com.hemoconnect.entity.enums.ComponentType;
import com.hemoconnect.entity.enums.MatchStatus;
import com.hemoconnect.entity.enums.UrgencyLevel;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class DonorMatchDto {
    private Long id;
    private Long requestId;
    private String requestCode;
    private String hospitalName;
    private String hospitalCity;
    private ComponentType componentType;
    private BloodGroup requestedBloodGroup;
    private UrgencyLevel urgencyLevel;
    private Long donorId;
    private String donorCode;
    private BloodGroup donorBloodGroup;
    private String donorCity;
    private BigDecimal approxLatitude;
    private BigDecimal approxLongitude;
    private BigDecimal distanceKm;
    private BigDecimal compatibilityScore;
    private BigDecimal availabilityScore;
    private BigDecimal distanceScore;
    private BigDecimal reliabilityScore;
    private BigDecimal totalMatchScore;
    private String explanationJson;
    private MatchStatus matchStatus;
    private boolean contactDisclosed;
    // Populated ONLY when contactDisclosed == true (after donor accepts)
    private String disclosedDonorName;
    private String disclosedDonorPhone;
    private String donorResponseNote;
    private LocalDateTime notifiedAt;
    private LocalDateTime respondedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getRequestId() { return requestId; }
    public void setRequestId(Long requestId) { this.requestId = requestId; }
    public String getRequestCode() { return requestCode; }
    public void setRequestCode(String requestCode) { this.requestCode = requestCode; }
    public String getHospitalName() { return hospitalName; }
    public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; }
    public String getHospitalCity() { return hospitalCity; }
    public void setHospitalCity(String hospitalCity) { this.hospitalCity = hospitalCity; }
    public ComponentType getComponentType() { return componentType; }
    public void setComponentType(ComponentType componentType) { this.componentType = componentType; }
    public BloodGroup getRequestedBloodGroup() { return requestedBloodGroup; }
    public void setRequestedBloodGroup(BloodGroup requestedBloodGroup) { this.requestedBloodGroup = requestedBloodGroup; }
    public UrgencyLevel getUrgencyLevel() { return urgencyLevel; }
    public void setUrgencyLevel(UrgencyLevel urgencyLevel) { this.urgencyLevel = urgencyLevel; }
    public Long getDonorId() { return donorId; }
    public void setDonorId(Long donorId) { this.donorId = donorId; }
    public String getDonorCode() { return donorCode; }
    public void setDonorCode(String donorCode) { this.donorCode = donorCode; }
    public BloodGroup getDonorBloodGroup() { return donorBloodGroup; }
    public void setDonorBloodGroup(BloodGroup donorBloodGroup) { this.donorBloodGroup = donorBloodGroup; }
    public String getDonorCity() { return donorCity; }
    public void setDonorCity(String donorCity) { this.donorCity = donorCity; }
    public BigDecimal getApproxLatitude() { return approxLatitude; }
    public void setApproxLatitude(BigDecimal approxLatitude) { this.approxLatitude = approxLatitude; }
    public BigDecimal getApproxLongitude() { return approxLongitude; }
    public void setApproxLongitude(BigDecimal approxLongitude) { this.approxLongitude = approxLongitude; }
    public BigDecimal getDistanceKm() { return distanceKm; }
    public void setDistanceKm(BigDecimal distanceKm) { this.distanceKm = distanceKm; }
    public BigDecimal getCompatibilityScore() { return compatibilityScore; }
    public void setCompatibilityScore(BigDecimal compatibilityScore) { this.compatibilityScore = compatibilityScore; }
    public BigDecimal getAvailabilityScore() { return availabilityScore; }
    public void setAvailabilityScore(BigDecimal availabilityScore) { this.availabilityScore = availabilityScore; }
    public BigDecimal getDistanceScore() { return distanceScore; }
    public void setDistanceScore(BigDecimal distanceScore) { this.distanceScore = distanceScore; }
    public BigDecimal getReliabilityScore() { return reliabilityScore; }
    public void setReliabilityScore(BigDecimal reliabilityScore) { this.reliabilityScore = reliabilityScore; }
    public BigDecimal getTotalMatchScore() { return totalMatchScore; }
    public void setTotalMatchScore(BigDecimal totalMatchScore) { this.totalMatchScore = totalMatchScore; }
    public String getExplanationJson() { return explanationJson; }
    public void setExplanationJson(String explanationJson) { this.explanationJson = explanationJson; }
    public MatchStatus getMatchStatus() { return matchStatus; }
    public void setMatchStatus(MatchStatus matchStatus) { this.matchStatus = matchStatus; }
    public boolean isContactDisclosed() { return contactDisclosed; }
    public void setContactDisclosed(boolean contactDisclosed) { this.contactDisclosed = contactDisclosed; }
    public String getDisclosedDonorName() { return disclosedDonorName; }
    public void setDisclosedDonorName(String disclosedDonorName) { this.disclosedDonorName = disclosedDonorName; }
    public String getDisclosedDonorPhone() { return disclosedDonorPhone; }
    public void setDisclosedDonorPhone(String disclosedDonorPhone) { this.disclosedDonorPhone = disclosedDonorPhone; }
    public String getDonorResponseNote() { return donorResponseNote; }
    public void setDonorResponseNote(String donorResponseNote) { this.donorResponseNote = donorResponseNote; }
    public LocalDateTime getNotifiedAt() { return notifiedAt; }
    public void setNotifiedAt(LocalDateTime notifiedAt) { this.notifiedAt = notifiedAt; }
    public LocalDateTime getRespondedAt() { return respondedAt; }
    public void setRespondedAt(LocalDateTime respondedAt) { this.respondedAt = respondedAt; }
}
