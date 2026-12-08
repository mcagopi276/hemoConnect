package com.hemoconnect.dto.donor;

import com.hemoconnect.entity.enums.BloodGroup;

public class DonorQrDto {
    private String donorCode;
    private String fullName;
    private BloodGroup bloodGroup;
    private String qrToken;
    private String qrImageBase64DataUrl;

    public String getDonorCode() { return donorCode; }
    public void setDonorCode(String donorCode) { this.donorCode = donorCode; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public BloodGroup getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(BloodGroup bloodGroup) { this.bloodGroup = bloodGroup; }
    public String getQrToken() { return qrToken; }
    public void setQrToken(String qrToken) { this.qrToken = qrToken; }
    public String getQrImageBase64DataUrl() { return qrImageBase64DataUrl; }
    public void setQrImageBase64DataUrl(String qrImageBase64DataUrl) { this.qrImageBase64DataUrl = qrImageBase64DataUrl; }
}
