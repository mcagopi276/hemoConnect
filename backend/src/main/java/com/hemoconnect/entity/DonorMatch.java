package com.hemoconnect.entity;

import com.hemoconnect.entity.enums.MatchStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

@Entity
@Table(name = "donor_matches",
        uniqueConstraints = @UniqueConstraint(name = "uk_match_req_donor", columnNames = {"request_id", "donor_id"}))
public class DonorMatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "request_id", nullable = false)
    private BloodRequest request;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "donor_id", nullable = false)
    private DonorProfile donor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "compatibility_rule_id")
    private BloodCompatibility compatibilityRule;

    @Column(name = "distance_km", nullable = false, precision = 6, scale = 2)
    private BigDecimal distanceKm;

    @Column(name = "compatibility_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal compatibilityScore;

    @Column(name = "availability_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal availabilityScore;

    @Column(name = "distance_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal distanceScore;

    @Column(name = "reliability_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal reliabilityScore;

    @Column(name = "total_match_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal totalMatchScore;

    @Column(name = "explanation_json", nullable = false, length = 4000)
    private String explanationJson;

    @Enumerated(EnumType.STRING)
    @Column(name = "match_status", nullable = false, length = 20)
    private MatchStatus matchStatus = MatchStatus.RECOMMENDED;

    @Column(name = "contact_disclosed", nullable = false)
    private boolean contactDisclosed = false;

    @Column(name = "donor_response_note", length = 255)
    private String donorResponseNote;

    @Column(name = "notified_at")
    private LocalDateTime notifiedAt;

    @Column(name = "responded_at")
    private LocalDateTime respondedAt;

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
    public BloodRequest getRequest() { return request; }
    public void setRequest(BloodRequest request) { this.request = request; }
    public DonorProfile getDonor() { return donor; }
    public void setDonor(DonorProfile donor) { this.donor = donor; }
    public BloodCompatibility getCompatibilityRule() { return compatibilityRule; }
    public void setCompatibilityRule(BloodCompatibility compatibilityRule) { this.compatibilityRule = compatibilityRule; }
    public BigDecimal getDistanceKm() { return distanceKm; }
    public void setDistanceKm(BigDecimal distanceKm) { this.distanceKm = distanceKm; }
    public BigDecimal getCompatibilityScore() { return compatibilityScore; }
    public void setCompatibilityScore(BigDecimal compatibilityScore) { this.compatibilityScore = compatibilityScore; }
    public BigDecimal getAvailabilityScore() { return availabilityScore; }
    public void setAvailabilityScore(BigDecimal availabilityScore) { this.availabilityScore = availabilityScore; }
    public BigDecimal getDistanceScore() { return distanceScore; }
    public void setDistanceScore(BigDecimal distanceScore) { this.distanceScore = distanceScore; }
    public BigDecimal getReliabilityScore() { return reliabilityScore; }
    public void setReliabilityScore(BigDecimal reliabilityScore) { this.reliabilityScore = reliabilityScore; }
    public BigDecimal getTotalMatchScore() { return totalMatchScore; }
    public void setTotalMatchScore(BigDecimal totalMatchScore) { this.totalMatchScore = totalMatchScore; }
    public String getExplanationJson() { return explanationJson; }
    public void setExplanationJson(String explanationJson) { this.explanationJson = explanationJson; }
    public MatchStatus getMatchStatus() { return matchStatus; }
    public void setMatchStatus(MatchStatus matchStatus) { this.matchStatus = matchStatus; }
    public boolean isContactDisclosed() { return contactDisclosed; }
    public void setContactDisclosed(boolean contactDisclosed) { this.contactDisclosed = contactDisclosed; }
    public String getDonorResponseNote() { return donorResponseNote; }
    public void setDonorResponseNote(String donorResponseNote) { this.donorResponseNote = donorResponseNote; }
    public LocalDateTime getNotifiedAt() { return notifiedAt; }
    public void setNotifiedAt(LocalDateTime notifiedAt) { this.notifiedAt = notifiedAt; }
    public LocalDateTime getRespondedAt() { return respondedAt; }
    public void setRespondedAt(LocalDateTime respondedAt) { this.respondedAt = respondedAt; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
