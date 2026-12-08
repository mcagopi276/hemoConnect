package com.hemoconnect.dto.request;

import com.hemoconnect.entity.enums.BloodGroup;
import com.hemoconnect.entity.enums.CompatibilityLevel;
import com.hemoconnect.entity.enums.ComponentType;
import com.hemoconnect.entity.enums.ValidationStatus;

import java.time.LocalDateTime;

public class BloodCompatibilityRuleDto {
    private Long id;
    private ComponentType componentType;
    private BloodGroup donorBloodGroup;
    private BloodGroup recipientBloodGroup;
    private CompatibilityLevel compatibilityLevel;
    private int priorityRank;
    private boolean requiresMedicalReview;
    private ValidationStatus validationStatus;
    private String validatedByName;
    private String validatedByCredential;
    private LocalDateTime validatedAt;
    private String guidelineReference;
    private String clinicalNotes;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public ComponentType getComponentType() { return componentType; }
    public void setComponentType(ComponentType componentType) { this.componentType = componentType; }
    public BloodGroup getDonorBloodGroup() { return donorBloodGroup; }
    public void setDonorBloodGroup(BloodGroup donorBloodGroup) { this.donorBloodGroup = donorBloodGroup; }
    public BloodGroup getRecipientBloodGroup() { return recipientBloodGroup; }
    public void setRecipientBloodGroup(BloodGroup recipientBloodGroup) { this.recipientBloodGroup = recipientBloodGroup; }
    public CompatibilityLevel getCompatibilityLevel() { return compatibilityLevel; }
    public void setCompatibilityLevel(CompatibilityLevel compatibilityLevel) { this.compatibilityLevel = compatibilityLevel; }
    public int getPriorityRank() { return priorityRank; }
    public void setPriorityRank(int priorityRank) { this.priorityRank = priorityRank; }
    public boolean isRequiresMedicalReview() { return requiresMedicalReview; }
    public void setRequiresMedicalReview(boolean requiresMedicalReview) { this.requiresMedicalReview = requiresMedicalReview; }
    public ValidationStatus getValidationStatus() { return validationStatus; }
    public void setValidationStatus(ValidationStatus validationStatus) { this.validationStatus = validationStatus; }
    public String getValidatedByName() { return validatedByName; }
    public void setValidatedByName(String validatedByName) { this.validatedByName = validatedByName; }
    public String getValidatedByCredential() { return validatedByCredential; }
    public void setValidatedByCredential(String validatedByCredential) { this.validatedByCredential = validatedByCredential; }
    public LocalDateTime getValidatedAt() { return validatedAt; }
    public void setValidatedAt(LocalDateTime validatedAt) { this.validatedAt = validatedAt; }
    public String getGuidelineReference() { return guidelineReference; }
    public void setGuidelineReference(String guidelineReference) { this.guidelineReference = guidelineReference; }
    public String getClinicalNotes() { return clinicalNotes; }
    public void setClinicalNotes(String clinicalNotes) { this.clinicalNotes = clinicalNotes; }
}
