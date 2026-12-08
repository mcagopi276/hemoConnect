package com.hemoconnect.reward;

import com.hemoconnect.entity.enums.RewardTier;

import java.time.Instant;
import java.util.List;

public class RewardSummaryDto {
    private Long donorId;
    private String donorCode;
    private int totalPoints;
    private int lifetimePoints;
    private RewardTier currentTier;
    private int streakCount;
    private String badgesJson;
    private Instant updatedAt;
    private List<RewardTransactionDto> recentTransactions;

    public Long getDonorId() { return donorId; }
    public void setDonorId(Long donorId) { this.donorId = donorId; }
    public String getDonorCode() { return donorCode; }
    public void setDonorCode(String donorCode) { this.donorCode = donorCode; }
    public int getTotalPoints() { return totalPoints; }
    public void setTotalPoints(int totalPoints) { this.totalPoints = totalPoints; }
    public int getLifetimePoints() { return lifetimePoints; }
    public void setLifetimePoints(int lifetimePoints) { this.lifetimePoints = lifetimePoints; }
    public RewardTier getCurrentTier() { return currentTier; }
    public void setCurrentTier(RewardTier currentTier) { this.currentTier = currentTier; }
    public int getStreakCount() { return streakCount; }
    public void setStreakCount(int streakCount) { this.streakCount = streakCount; }
    public String getBadgesJson() { return badgesJson; }
    public void setBadgesJson(String badgesJson) { this.badgesJson = badgesJson; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
    public List<RewardTransactionDto> getRecentTransactions() { return recentTransactions; }
    public void setRecentTransactions(List<RewardTransactionDto> recentTransactions) { this.recentTransactions = recentTransactions; }
}
