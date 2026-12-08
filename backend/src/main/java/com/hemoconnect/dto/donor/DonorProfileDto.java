package com.hemoconnect.dto.donor;

import com.hemoconnect.entity.enums.BloodGroup;
import com.hemoconnect.entity.enums.Gender;
import com.hemoconnect.entity.enums.ScreeningStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DonorProfileDto {
    private Long id;
    private Long userId;
    private String fullName;
    private String email;
    private String phone;
    private String donorCode;
    private BloodGroup bloodGroup;
    private LocalDate dateOfBirth;
    private Gender gender;
    private BigDecimal weightKg;
    private String addressLine;
    private String city;
    private String state;
    private String postalCode;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private BigDecimal approxLatitude;
    private BigDecimal approxLongitude;
    private boolean available;
    private boolean emergencyOptIn;
    private LocalDate lastDonationDate;
    private int configuredGapDays;
    private LocalDate nextEligibleDate;
    private ScreeningStatus screeningStatus;
    private String deferralReason;
    private LocalDate deferralUntilDate;
    private int totalDonations;
    private String qrToken;
    private boolean privacyHideExactLocation;
    private String medicalNotice = "Prototype 90-day gap is an initial scheduling filter only. Final donor eligibility is decided by qualified blood-bank medical personnel.";

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getDonorCode() { return donorCode; }
    public void setDonorCode(String donorCode) { this.donorCode = donorCode; }
    public BloodGroup getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(BloodGroup bloodGroup) { this.bloodGroup = bloodGroup; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public Gender getGender() { return gender; }
    public void setGender(Gender gender) { this.gender = gender; }
    public BigDecimal getWeightKg() { return weightKg; }
    public void setWeightKg(BigDecimal weightKg) { this.weightKg = weightKg; }
    public String getAddressLine() { return addressLine; }
    public void setAddressLine(String addressLine) { this.addressLine = addressLine; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }
    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }
    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }
    public BigDecimal getApproxLatitude() { return approxLatitude; }
    public void setApproxLatitude(BigDecimal approxLatitude) { this.approxLatitude = approxLatitude; }
    public BigDecimal getApproxLongitude() { return approxLongitude; }
    public void setApproxLongitude(BigDecimal approxLongitude) { this.approxLongitude = approxLongitude; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public boolean isEmergencyOptIn() { return emergencyOptIn; }
    public void setEmergencyOptIn(boolean emergencyOptIn) { this.emergencyOptIn = emergencyOptIn; }
    public LocalDate getLastDonationDate() { return lastDonationDate; }
    public void setLastDonationDate(LocalDate lastDonationDate) { this.lastDonationDate = lastDonationDate; }
    public int getConfiguredGapDays() { return configuredGapDays; }
    public void setConfiguredGapDays(int configuredGapDays) { this.configuredGapDays = configuredGapDays; }
    public LocalDate getNextEligibleDate() { return nextEligibleDate; }
    public void setNextEligibleDate(LocalDate nextEligibleDate) { this.nextEligibleDate = nextEligibleDate; }
    public ScreeningStatus getScreeningStatus() { return screeningStatus; }
    public void setScreeningStatus(ScreeningStatus screeningStatus) { this.screeningStatus = screeningStatus; }
    public String getDeferralReason() { return deferralReason; }
    public void setDeferralReason(String deferralReason) { this.deferralReason = deferralReason; }
    public LocalDate getDeferralUntilDate() { return deferralUntilDate; }
    public void setDeferralUntilDate(LocalDate deferralUntilDate) { this.deferralUntilDate = deferralUntilDate; }
    public int getTotalDonations() { return totalDonations; }
    public void setTotalDonations(int totalDonations) { this.totalDonations = totalDonations; }
    public String getQrToken() { return qrToken; }
    public void setQrToken(String qrToken) { this.qrToken = qrToken; }
    public boolean isPrivacyHideExactLocation() { return privacyHideExactLocation; }
    public void setPrivacyHideExactLocation(boolean privacyHideExactLocation) { this.privacyHideExactLocation = privacyHideExactLocation; }
    public String getMedicalNotice() { return medicalNotice; }
    public void setMedicalNotice(String medicalNotice) { this.medicalNotice = medicalNotice; }
}
