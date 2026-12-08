package com.hemoconnect.dto.donor;

import com.hemoconnect.entity.enums.BloodGroup;
import com.hemoconnect.entity.enums.ScreeningStatus;

import java.math.BigDecimal;

/**
 * Privacy-preserving donor search/map projection.
 * Exposes ONLY coarse approxLatitude/approxLongitude (~1.1 km) and NEVER exposes
 * donor phone, email, exact street address, or exact GPS coordinates.
 */
public class DonorPublicMapDto {
    private Long donorId;
    private String donorCode;
    private BloodGroup bloodGroup;
    private String city;
    private String state;
    private BigDecimal approxLatitude;
    private BigDecimal approxLongitude;
    private boolean available;
    private boolean emergencyOptIn;
    private ScreeningStatus screeningStatus;
    private int totalDonations;
    private Double approxDistanceKm;

    public Long getDonorId() { return donorId; }
    public void setDonorId(Long donorId) { this.donorId = donorId; }
    public String getDonorCode() { return donorCode; }
    public void setDonorCode(String donorCode) { this.donorCode = donorCode; }
    public BloodGroup getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(BloodGroup bloodGroup) { this.bloodGroup = bloodGroup; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public BigDecimal getApproxLatitude() { return approxLatitude; }
    public void setApproxLatitude(BigDecimal approxLatitude) { this.approxLatitude = approxLatitude; }
    public BigDecimal getApproxLongitude() { return approxLongitude; }
    public void setApproxLongitude(BigDecimal approxLongitude) { this.approxLongitude = approxLongitude; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public boolean isEmergencyOptIn() { return emergencyOptIn; }
    public void setEmergencyOptIn(boolean emergencyOptIn) { this.emergencyOptIn = emergencyOptIn; }
    public ScreeningStatus getScreeningStatus() { return screeningStatus; }
    public void setScreeningStatus(ScreeningStatus screeningStatus) { this.screeningStatus = screeningStatus; }
    public int getTotalDonations() { return totalDonations; }
    public void setTotalDonations(int totalDonations) { this.totalDonations = totalDonations; }
    public Double getApproxDistanceKm() { return approxDistanceKm; }
    public void setApproxDistanceKm(Double approxDistanceKm) { this.approxDistanceKm = approxDistanceKm; }
}
