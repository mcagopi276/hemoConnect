package com.hemoconnect.ai;

import com.hemoconnect.entity.enums.ChatbotSourceMode;
import com.hemoconnect.entity.enums.LanguageCode;

import java.math.BigDecimal;

public class ChatbotResponse {
    private String conversationUuid;
    private LanguageCode language;
    private String reply;
    private ChatbotSourceMode sourceMode;
    private String kbArticleCode;
    private BigDecimal confidenceScore;
    private String medicalDisclaimer;

    public String getConversationUuid() { return conversationUuid; }
    public void setConversationUuid(String conversationUuid) { this.conversationUuid = conversationUuid; }
    public LanguageCode getLanguage() { return language; }
    public void setLanguage(LanguageCode language) { this.language = language; }
    public String getReply() { return reply; }
    public void setReply(String reply) { this.reply = reply; }
    public ChatbotSourceMode getSourceMode() { return sourceMode; }
    public void setSourceMode(ChatbotSourceMode sourceMode) { this.sourceMode = sourceMode; }
    public String getKbArticleCode() { return kbArticleCode; }
    public void setKbArticleCode(String kbArticleCode) { this.kbArticleCode = kbArticleCode; }
    public BigDecimal getConfidenceScore() { return confidenceScore; }
    public void setConfidenceScore(BigDecimal confidenceScore) { this.confidenceScore = confidenceScore; }
    public String getMedicalDisclaimer() { return medicalDisclaimer; }
    public void setMedicalDisclaimer(String medicalDisclaimer) { this.medicalDisclaimer = medicalDisclaimer; }
}
