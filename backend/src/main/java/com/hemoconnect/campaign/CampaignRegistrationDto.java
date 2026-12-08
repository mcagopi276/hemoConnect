package com.hemoconnect.campaign;

import com.hemoconnect.entity.enums.BloodGroup;
import com.hemoconnect.entity.enums.RegistrationStatus;

import java.time.Instant;
import java.time.LocalDateTime;

public class CampaignRegistrationDto {
    private Long id;
    private Long campaignId;
    private String campaignTitle;
    private Long donorId;
    private String donorCode;
    private String donorName;
    private BloodGroup donorBloodGroup;
    private String preferredSlot;
    private RegistrationStatus registrationStatus;
    private Instant registeredAt;
    private LocalDateTime checkedInAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCampaignId() { return campaignId; }
    public void setCampaignId(Long campaignId) { this.campaignId = campaignId; }
    public String getCampaignTitle() { return campaignTitle; }
    public void setCampaignTitle(String campaignTitle) { this.campaignTitle = campaignTitle; }
    public Long getDonorId() { return donorId; }
    public void setDonorId(Long donorId) { this.donorId = donorId; }
    public String getDonorCode() { return donorCode; }
    public void setDonorCode(String donorCode) { this.donorCode = donorCode; }
    public String getDonorName() { return donorName; }
    public void setDonorName(String donorName) { this.donorName = donorName; }
    public BloodGroup getDonorBloodGroup() { return donorBloodGroup; }
    public void setDonorBloodGroup(BloodGroup donorBloodGroup) { this.donorBloodGroup = donorBloodGroup; }
    public String getPreferredSlot() { return preferredSlot; }
    public void setPreferredSlot(String preferredSlot) { this.preferredSlot = preferredSlot; }
    public RegistrationStatus getRegistrationStatus() { return registrationStatus; }
    public void setRegistrationStatus(RegistrationStatus registrationStatus) { this.registrationStatus = registrationStatus; }
    public Instant getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(Instant registeredAt) { this.registeredAt = registeredAt; }
    public LocalDateTime getCheckedInAt() { return checkedInAt; }
    public void setCheckedInAt(LocalDateTime checkedInAt) { this.checkedInAt = checkedInAt; }
}
