package com.hemoconnect.dto.donor;

public class DonorAvailabilityRequest {
    private boolean available;
    private boolean emergencyOptIn;

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public boolean isEmergencyOptIn() { return emergencyOptIn; }
    public void setEmergencyOptIn(boolean emergencyOptIn) { this.emergencyOptIn = emergencyOptIn; }
}
