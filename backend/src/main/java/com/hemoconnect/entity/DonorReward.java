package com.hemoconnect.entity;

import com.hemoconnect.entity.enums.RewardTier;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "donor_rewards")
public class DonorReward {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "donor_id", nullable = false, unique = true)
    private DonorProfile donor;

    @Column(name = "total_points", nullable = false)
    private int totalPoints = 0;

    @Column(name = "lifetime_points", nullable = false)
    private int lifetimePoints = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "current_tier", nullable = false, length = 25)
    private RewardTier currentTier = RewardTier.BRONZE;

    @Column(name = "badges_json", nullable = false, length = 4000)
    private String badgesJson = "[]";

    @Column(name = "streak_count", nullable = false)
    private int streakCount = 0;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public DonorProfile getDonor() { return donor; }
    public void setDonor(DonorProfile donor) { this.donor = donor; }
    public int getTotalPoints() { return totalPoints; }
    public void setTotalPoints(int totalPoints) { this.totalPoints = totalPoints; }
    public int getLifetimePoints() { return lifetimePoints; }
    public void setLifetimePoints(int lifetimePoints) { this.lifetimePoints = lifetimePoints; }
    public RewardTier getCurrentTier() { return currentTier; }
    public void setCurrentTier(RewardTier currentTier) { this.currentTier = currentTier; }
    public String getBadgesJson() { return badgesJson; }
    public void setBadgesJson(String badgesJson) { this.badgesJson = badgesJson; }
    public int getStreakCount() { return streakCount; }
    public void setStreakCount(int streakCount) { this.streakCount = streakCount; }
    public Instant getUpdatedAt() { return updatedAt; }
}
