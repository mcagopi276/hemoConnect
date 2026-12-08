package com.hemoconnect.dto.hospital;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public class HospitalUpdateRequest {

    @NotBlank(message = "Contact person name is required")
    @Size(max = 120)
    private String contactPersonName;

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

    @NotNull @DecimalMin("-90.0") @DecimalMax("90.0")
    private BigDecimal latitude;

    @NotNull @DecimalMin("-180.0") @DecimalMax("180.0")
    private BigDecimal longitude;

    @Min(1) @Max(50)
    private int lowStockThresholdUnits = 5;

    public String getContactPersonName() { return contactPersonName; }
    public void setContactPersonName(String contactPersonName) { this.contactPersonName = contactPersonName; }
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
