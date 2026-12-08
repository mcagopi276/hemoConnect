package com.hemoconnect.campaign;

import com.hemoconnect.entity.enums.CampaignStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

public class CampaignDto {
    private Long id;
    private String campaignCode;
    private Long organizerHospitalId;
    private String organizerHospitalName;
    private String title;
    private String description;
    private String venueName;
    private String addressLine;
    private String city;
    private String state;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private LocalDateTime startDatetime;
    private LocalDateTime endDatetime;
    private int targetUnits;
    private int registeredCount;
    private int collectedUnits;
    private CampaignStatus status;
    private Instant createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCampaignCode() { return campaignCode; }
    public void setCampaignCode(String campaignCode) { this.campaignCode = campaignCode; }
    public Long getOrganizerHospitalId() { return organizerHospitalId; }
    public void setOrganizerHospitalId(Long organizerHospitalId) { this.organizerHospitalId = organizerHospitalId; }
    public String getOrganizerHospitalName() { return organizerHospitalName; }
    public void setOrganizerHospitalName(String organizerHospitalName) { this.organizerHospitalName = organizerHospitalName; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getVenueName() { return venueName; }
    public void setVenueName(String venueName) { this.venueName = venueName; }
    public String getAddressLine() { return addressLine; }
    public void setAddressLine(String addressLine) { this.addressLine = addressLine; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }
    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }
    public LocalDateTime getStartDatetime() { return startDatetime; }
    public void setStartDatetime(LocalDateTime startDatetime) { this.startDatetime = startDatetime; }
    public LocalDateTime getEndDatetime() { return endDatetime; }
    public void setEndDatetime(LocalDateTime endDatetime) { this.endDatetime = endDatetime; }
    public int getTargetUnits() { return targetUnits; }
    public void setTargetUnits(int targetUnits) { this.targetUnits = targetUnits; }
    public int getRegisteredCount() { return registeredCount; }
    public void setRegisteredCount(int registeredCount) { this.registeredCount = registeredCount; }
    public int getCollectedUnits() { return collectedUnits; }
    public void setCollectedUnits(int collectedUnits) { this.collectedUnits = collectedUnits; }
    public CampaignStatus getStatus() { return status; }
    public void setStatus(CampaignStatus status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
