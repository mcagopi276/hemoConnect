package com.hemoconnect.dto.auth;

import com.hemoconnect.entity.enums.HospitalType;
import com.hemoconnect.entity.enums.LanguageCode;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public class HospitalRegisterRequest {

    @NotBlank(message = "Contact full name is required")
    @Size(min = 2, max = 120)
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Size(max = 150)
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 72, message = "Password must be at least 8 characters")
    private String password;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "Phone must contain 10 to 15 digits")
    private String phone;

    private LanguageCode preferredLanguage = LanguageCode.en;

    @NotBlank(message = "Hospital name is required")
    @Size(max = 180)
    private String hospitalName;

    @NotBlank(message = "License/Registration number is required")
    @Size(max = 80)
    private String registrationNumber;

    @NotNull(message = "Hospital type is required")
    private HospitalType hospitalType;

    private boolean hasBloodBank = true;

    @NotBlank(message = "Emergency phone is required")
    @Size(max = 20)
    private String emergencyPhone;

    @NotBlank(message = "Address is required")
    @Size(max = 255)
    private String addressLine;

    @NotBlank(message = "City is required")
    @Size(max = 100)
    private String city;

    @NotBlank(message = "State is required")
    @Size(max = 100)
    private String state;

    @NotBlank(message = "Postal code is required")
    @Size(max = 20)
    private String postalCode;

    @NotNull(message = "Latitude is required")
    @DecimalMin("-90.0") @DecimalMax("90.0")
    private BigDecimal latitude;

    @NotNull(message = "Longitude is required")
    @DecimalMin("-180.0") @DecimalMax("180.0")
    private BigDecimal longitude;

    @Min(1) @Max(50)
    private int lowStockThresholdUnits = 5;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public LanguageCode getPreferredLanguage() { return preferredLanguage; }
    public void setPreferredLanguage(LanguageCode preferredLanguage) { this.preferredLanguage = preferredLanguage; }
    public String getHospitalName() { return hospitalName; }
    public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; }
    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
    public HospitalType getHospitalType() { return hospitalType; }
    public void setHospitalType(HospitalType hospitalType) { this.hospitalType = hospitalType; }
    public boolean isHasBloodBank() { return hasBloodBank; }
    public void setHasBloodBank(boolean hasBloodBank) { this.hasBloodBank = hasBloodBank; }
    public String getEmergencyPhone() { return emergencyPhone; }
    public void setEmergencyPhone(String emergencyPhone) { this.emergencyPhone = emergencyPhone; }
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
    public int getLowStockThresholdUnits() { return lowStockThresholdUnits; }
    public void setLowStockThresholdUnits(int lowStockThresholdUnits) { this.lowStockThresholdUnits = lowStockThresholdUnits; }
}
