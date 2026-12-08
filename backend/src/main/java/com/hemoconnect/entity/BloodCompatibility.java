package com.hemoconnect.entity;

import com.hemoconnect.entity.enums.BloodGroup;
import com.hemoconnect.entity.enums.CompatibilityLevel;
import com.hemoconnect.entity.enums.ComponentType;
import com.hemoconnect.entity.enums.ValidationStatus;
import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDateTime;

@Entity
@Table(name = "blood_compatibility",
        uniqueConstraints = @UniqueConstraint(name = "uk_compat_rule",
                columnNames = {"component_type", "donor_blood_group", "recipient_blood_group"}))
public class BloodCompatibility {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "component_type", nullable = false, length = 25)
    private ComponentType componentType;

    @Enumerated(EnumType.STRING)
    @Column(name = "donor_blood_group", nullable = false, length = 10)
    private BloodGroup donorBloodGroup;

    @Enumerated(EnumType.STRING)
    @Column(name = "recipient_blood_group", nullable = false, length = 10)
    private BloodGroup recipientBloodGroup;

    @Enumerated(EnumType.STRING)
    @Column(name = "compatibility_level", nullable = false, length = 30)
    private CompatibilityLevel compatibilityLevel;

    @Column(name = "priority_rank", nullable = false)
    private int priorityRank;

    @Column(name = "requires_medical_review", nullable = false)
    private boolean requiresMedicalReview = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "validation_status", nullable = false, length = 25)
    private ValidationStatus validationStatus = ValidationStatus.PENDING_VALIDATION;

    @Column(name = "validated_by_name", length = 120)
    private String validatedByName;

    @Column(name = "validated_by_credential", length = 120)
    private String validatedByCredential;

    @Column(name = "validated_at")
    private LocalDateTime validatedAt;

    @Column(name = "guideline_reference", nullable = false, length = 150)
    private String guidelineReference;

    @Column(name = "clinical_notes", nullable = false, length = 255)
    private String clinicalNotes;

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
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
