package com.hemoconnect.reward;

import com.hemoconnect.entity.enums.RewardTransactionType;

import java.time.Instant;

public class RewardTransactionDto {
    private Long id;
    private RewardTransactionType transactionType;
    private int pointsDelta;
    private String description;
    private Instant createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public RewardTransactionType getTransactionType() { return transactionType; }
    public void setTransactionType(RewardTransactionType transactionType) { this.transactionType = transactionType; }
    public int getPointsDelta() { return pointsDelta; }
    public void setPointsDelta(int pointsDelta) { this.pointsDelta = pointsDelta; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
