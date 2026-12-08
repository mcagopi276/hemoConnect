package com.hemoconnect.ai;

import com.hemoconnect.entity.enums.ChatbotSourceMode;
import com.hemoconnect.entity.enums.LanguageCode;
import com.hemoconnect.entity.enums.SenderType;

import java.math.BigDecimal;
import java.time.Instant;

public class ChatbotMessageDto {
    private Long id;
    private SenderType senderType;
    private String messageText;
    private ChatbotSourceMode sourceMode;
    private String kbArticleCode;
    private BigDecimal confidenceScore;
    private boolean disclaimerShown;
    private Instant createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public SenderType getSenderType() { return senderType; }
    public void setSenderType(SenderType senderType) { this.senderType = senderType; }
    public String getMessageText() { return messageText; }
    public void setMessageText(String messageText) { this.messageText = messageText; }
    public ChatbotSourceMode getSourceMode() { return sourceMode; }
    public void setSourceMode(ChatbotSourceMode sourceMode) { this.sourceMode = sourceMode; }
    public String getKbArticleCode() { return kbArticleCode; }
    public void setKbArticleCode(String kbArticleCode) { this.kbArticleCode = kbArticleCode; }
    public BigDecimal getConfidenceScore() { return confidenceScore; }
    public void setConfidenceScore(BigDecimal confidenceScore) { this.confidenceScore = confidenceScore; }
    public boolean isDisclaimerShown() { return disclaimerShown; }
    public void setDisclaimerShown(boolean disclaimerShown) { this.disclaimerShown = disclaimerShown; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
