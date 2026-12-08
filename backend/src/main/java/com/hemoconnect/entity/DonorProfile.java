package com.hemoconnect.entity;

import com.hemoconnect.entity.enums.BloodGroup;
import com.hemoconnect.entity.enums.Gender;
import com.hemoconnect.entity.enums.ScreeningStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "donor_profiles")
public class DonorProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "donor_code", nullable = false, unique = true, length = 30)
    private String donorCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "blood_group", nullable = false, length = 10)
    private BloodGroup bloodGroup;

    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private Gender gender;

    @Column(name = "weight_kg", nullable = false, precision = 5, scale = 2)
    private BigDecimal weightKg;

    @Column(name = "address_line", length = 255)
    private String addressLine;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 100)
    private String state;

    @Column(name = "postal_code", nullable = false, length = 20)
    private String postalCode;

    @Column(nullable = false, precision = 9, scale = 6)
    private BigDecimal latitude;

    @Column(nullable = false, precision = 9, scale = 6)
    private BigDecimal longitude;

    @Column(name = "approx_latitude", nullable = false, precision = 7, scale = 4)
    private BigDecimal approxLatitude;

    @Column(name = "approx_longitude", nullable = false, precision = 7, scale = 4)
    private BigDecimal approxLongitude;

    @Column(name = "is_available", nullable = false)
    private boolean available = true;

    @Column(name = "emergency_opt_in", nullable = false)
    private boolean emergencyOptIn = true;

    @Column(name = "last_donation_date")
    private LocalDate lastDonationDate;

    @Column(name = "configured_gap_days", nullable = false)
    private int configuredGapDays = 90;

    @Column(name = "next_eligible_date")
    private LocalDate nextEligibleDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "screening_status", nullable = false, length = 40)
    private ScreeningStatus screeningStatus = ScreeningStatus.PENDING_CLINICAL_SCREENING;

    @Column(name = "deferral_reason", length = 255)
    private String deferralReason;

    @Column(name = "deferral_until_date")
    private LocalDate deferralUntilDate;

    @Column(name = "total_donations", nullable = false)
    private int totalDonations = 0;

    @Column(name = "qr_token", nullable = false, unique = true, length = 120)
    private String qrToken;

    @Column(name = "privacy_hide_exact_location", nullable = false)
    private boolean privacyHideExactLocation = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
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
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
