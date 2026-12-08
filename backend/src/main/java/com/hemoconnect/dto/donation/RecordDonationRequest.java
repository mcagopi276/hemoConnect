package com.hemoconnect.dto.donation;

import com.hemoconnect.entity.enums.ComponentType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public class RecordDonationRequest {

    @NotNull(message = "Donor ID is required")
    private Long donorId;

    private Long requestId;
    private Long appointmentId;
    private Long campaignId;

    @NotNull(message = "Component type is required")
    private ComponentType componentType = ComponentType.WHOLE_BLOOD;

    @Min(1) @Max(2)
    private int unitsDonated = 1;

    @Min(100) @Max(600)
    private int volumeMl = 350;

    @NotNull(message = "Donation date is required")
    @PastOrPresent(message = "Donation date cannot be in the future")
    private LocalDate donationDate;

    @DecimalMin("10.0") @DecimalMax("22.0")
    private BigDecimal hemoglobinGDl;

    @NotBlank(message = "Screening medical officer name/ID is required")
    @Size(max = 120)
    private String screeningClearedBy;

    private boolean clearImmediately = false;
    private boolean autoCreateQuarantineBatch = true;

    @Size(max = 255)
    private String remarks;

    public Long getDonorId() { return donorId; }
    public void setDonorId(Long donorId) { this.donorId = donorId; }
    public Long getRequestId() { return requestId; }
    public void setRequestId(Long requestId) { this.requestId = requestId; }
    public Long getAppointmentId() { return appointmentId; }
    public void setAppointmentId(Long appointmentId) { this.appointmentId = appointmentId; }
    public Long getCampaignId() { return campaignId; }
    public void setCampaignId(Long campaignId) { this.campaignId = campaignId; }
    public ComponentType getComponentType() { return componentType; }
    public void setComponentType(ComponentType componentType) { this.componentType = componentType; }
    public int getUnitsDonated() { return unitsDonated; }
    public void setUnitsDonated(int unitsDonated) { this.unitsDonated = unitsDonated; }
    public int getVolumeMl() { return volumeMl; }
    public void setVolumeMl(int volumeMl) { this.volumeMl = volumeMl; }
    public LocalDate getDonationDate() { return donationDate; }
    public void setDonationDate(LocalDate donationDate) { this.donationDate = donationDate; }
    public BigDecimal getHemoglobinGDl() { return hemoglobinGDl; }
    public void setHemoglobinGDl(BigDecimal hemoglobinGDl) { this.hemoglobinGDl = hemoglobinGDl; }
    public String getScreeningClearedBy() { return screeningClearedBy; }
    public void setScreeningClearedBy(String screeningClearedBy) { this.screeningClearedBy = screeningClearedBy; }
    public boolean isClearImmediately() { return clearImmediately; }
    public void setClearImmediately(boolean clearImmediately) { this.clearImmediately = clearImmediately; }
    public boolean isAutoCreateQuarantineBatch() { return autoCreateQuarantineBatch; }
    public void setAutoCreateQuarantineBatch(boolean autoCreateQuarantineBatch) { this.autoCreateQuarantineBatch = autoCreateQuarantineBatch; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
