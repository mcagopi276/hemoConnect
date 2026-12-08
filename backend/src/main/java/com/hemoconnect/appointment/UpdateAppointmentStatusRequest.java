package com.hemoconnect.appointment;

import com.hemoconnect.entity.enums.AppointmentStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class UpdateAppointmentStatusRequest {
    @NotNull(message = "Status is required")
    private AppointmentStatus status;

    @Size(max = 255)
    private String reason;

    public AppointmentStatus getStatus() { return status; }
    public void setStatus(AppointmentStatus status) { this.status = status; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
